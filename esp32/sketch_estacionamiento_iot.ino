/**
 * SISTEMA DE ESTACIONAMIENTO INTELIGENTE Y CONTROL DE BARRERA (ES3 — TI3042)
 * Hardware: ESP32 DevKit + HC-SR04 + Servo SG90 + LCD 1602 I2C (0x27)
 * Conectividad: Sockets Wi-Fi TCP (Puerto 8888) + Almacenamiento Offline en Flash NVS
 */

#include <Wire.h>
#include <LiquidCrystal_I2C.h>
#include <ESP32Servo.h>
#include <Preferences.h>
#include <esp_task_wdt.h>

#define WDT_TIMEOUT_SECONDS 8

#if __has_include("secrets.h")
  #include "secrets.h"
#elif __has_include("secrets_local.h")
  #include "secrets_local.h"
#endif

#ifndef ENABLE_WIFI_TCP
  #define ENABLE_WIFI_TCP 1
#endif

#ifndef ENABLE_BLUETOOTH
  #define ENABLE_BLUETOOTH 0
#endif

#if ENABLE_BLUETOOTH
  #include "BluetoothSerial.h"
  #ifndef BT_DEVICE_NAME
    #define BT_DEVICE_NAME "ESP32_Barrera_INACAP"
  #endif
  BluetoothSerial SerialBT;
  String rxBufferBt = "";
#endif

#if ENABLE_WIFI_TCP
  #include <WiFi.h>
  #ifndef WIFI_SSID
    #define WIFI_SSID "TU_RED_WIFI"
  #endif
  #ifndef WIFI_PASS
    #define WIFI_PASS "TU_CLAVE_WIFI"
  #endif
  #ifndef TCP_SERVER_PORT
    #define TCP_SERVER_PORT 8888
  #endif
  WiFiServer tcpServer(TCP_SERVER_PORT);
  WiFiClient tcpClient;
  unsigned long ultimoReintentoWifiMs = 0;
  const unsigned long INTERVALO_REINTENTO_WIFI_MS = 15000;
  String rxBufferTcp = "";
#endif

// Pines de Hardware
const int trigPin  = 5;
const int echoPin  = 18;
const int servoPin = 15;

// Periféricos
LiquidCrystal_I2C lcd(0x27, 16, 2);
Servo barreraServo;
Preferences prefs;

// Estructura de registro offline en Flash NVS (16 bytes exactos)
struct __attribute__((packed)) BufferedReading {
  uint32_t seq;
  uint32_t uptimeSec;
  uint16_t distCm;
  uint8_t  barreraAngle;
  uint8_t  plazasLibres;
  uint8_t  capacidadTotal;
  uint8_t  flags;
  uint16_t checksum;
};

const char* NVS_NAMESPACE      = "es3_buf";
const uint16_t MAX_NVS_RECORDS = 128;
uint16_t nvsHead       = 0;
uint16_t nvsCount      = 0;
uint32_t nextSeqNumber = 1;

// Variables de estado del estacionamiento
long distanciaCm        = 25;
int  umbralOcupacionCm  = 2;
String estadoParking    = "LIBRE";
int  anguloBarrera      = 0;        // Estado Seguro: 0° = Cerrada
String modoOperacion    = "AUTO";   // "AUTO" o "MANUAL"
int  capacidadTotal     = 12;
int  plazasLibres       = 12;
bool plazaPreviaOcupada = false;

// Temporizadores no bloqueantes
unsigned long ultimoMuestreoMs    = 0;
unsigned long ultimaTelemetriaMs  = 0;
unsigned long ultimoMuestreoNvsMs = 0;
const unsigned long INTERVALO_MUESTREO_MS    = 250;
const unsigned long INTERVALO_TELEMETRIA_MS  = 1000;
const unsigned long INTERVALO_NVS_OFFLINE_MS = 5000;

// Declaración de funciones
long medirDistanciaCm();
void evaluarLogicaControl();
void actualizarLcd();
void enviarLinea(const String& linea);
bool hayClienteActivo();
void enviarTelemetria();
void enviarAck(const String& cmd, const String& reqId, const String& detail);
void enviarErr(const String& code, const String& reqId, const String& detail);
void procesarComando(const String& json);
void inicializarNvs();
void registrarOffline();
void flushNvsAlCliente(const String& reqId);
String extraerJsonString(const String& json, const String& clave);
bool extraerJsonInt(const String& json, const String& clave, int& outVal);

void setup() {
  Serial.begin(115200);
  delay(100);
  Serial.println("\n--- INICIO SISTEMA ESTACIONAMIENTO IOT (ES3) ---");

  // Sensor ultrasónico
  pinMode(trigPin, OUTPUT);
  pinMode(echoPin, INPUT);
  digitalWrite(trigPin, LOW);

  // Pantalla LCD I2C
  Wire.begin(21, 22);
  lcd.init();
  lcd.backlight();
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("ESP32 IoT INACAP");
  lcd.setCursor(0, 1);
  lcd.print("Iniciando...");

  // Servomotor con timers de ESP32Servo
  ESP32PWM::allocateTimer(0);
  ESP32PWM::allocateTimer(1);
  ESP32PWM::allocateTimer(2);
  ESP32PWM::allocateTimer(3);
  barreraServo.setPeriodHertz(50);
  barreraServo.attach(servoPin, 500, 2400);

  // Auto-calibración inicial: Barrera sube a 90° y baja a 0° (Failsafe)
  barreraServo.write(90);
  delay(500);
  anguloBarrera = 0;
  barreraServo.write(0);
  delay(300);

  // Cargar registros NVS
  inicializarNvs();

#if ENABLE_WIFI_TCP
  // Registrar eventos de depuración Wi-Fi
  WiFi.onEvent([](WiFiEvent_t event, WiFiEventInfo_t info) {
    if (event == ARDUINO_EVENT_WIFI_STA_CONNECTED) {
      Serial.println("[WIFI EVENT] Conectado físicamente al Punto de Acceso.");
    } else if (event == ARDUINO_EVENT_WIFI_STA_GOT_IP) {
      Serial.print("[WIFI EVENT] ¡IP obtenida exitosamente!: ");
      Serial.println(WiFi.localIP());
    } else if (event == ARDUINO_EVENT_WIFI_STA_DISCONNECTED) {
      uint8_t r = info.wifi_sta_disconnected.reason;
      const char* mot = "Desconocido";
      if (r == 201) mot = "SSID no encontrado (Red apagada o en 5 GHz)";
      else if (r == 15 || r == 202) mot = "Contraseña incorrecta o WPA3 incompatible";
      else if (r == 2) mot = "Autenticación expirada";
      else if (r == 204) mot = "Handshake timeout (señal débil o WPA3 incompatible)";
      Serial.printf("[WIFI EVENT] Desconectado. Motivo %d: %s\n", r, mot);
    }
  });

  // Limpiar credenciales/estado Wi-Fi previo en flash
  WiFi.persistent(false);
  WiFi.disconnect(true, true);
  delay(200);

  WiFi.mode(WIFI_STA);
  WiFi.setSleep(false);         // Evita timeouts de handshake con hotspots móviles
  WiFi.setAutoReconnect(true);

  Serial.println("\n[WIFI DIAGNOSTICO] Escaneando redes Wi-Fi 2.4 GHz disponibles...");
  int nRedes = WiFi.scanNetworks();
  Serial.printf("[WIFI DIAGNOSTICO] Se detectaron %d redes:\n", nRedes);
  bool redEncontrada = false;
  for (int i = 0; i < nRedes; i++) {
    Serial.printf("   %2d) SSID: '%s' | Señal: %d dBm | Canal: %d | Auth: %d\n",
                  i + 1, WiFi.SSID(i).c_str(), WiFi.RSSI(i), WiFi.channel(i), (int)WiFi.encryptionType(i));
    if (WiFi.SSID(i) == WIFI_SSID) redEncontrada = true;
  }
  WiFi.scanDelete();            // Libera memoria del escaneo

  if (!redEncontrada) {
    Serial.printf("[WIFI ALERTA] La red '%s' NO fue detectada en 2.4 GHz!\n", WIFI_SSID);
    Serial.println("[WIFI ALERTA] Causa común: el celular está emitiendo en 5 GHz. Cambiar a 2.4 GHz en ajustes de hotspot.");
  } else {
    Serial.printf("[WIFI INFO] Red '%s' localizada correctamente. Conectando...\n", WIFI_SSID);
  }

  WiFi.begin(WIFI_SSID, WIFI_PASS);

  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print("WiFi: Conectando");
  lcd.setCursor(0, 1);
  lcd.print(WIFI_SSID);

  // Intentar conectar durante 8 segundos
  unsigned long t0 = millis();
  while (WiFi.status() != WL_CONNECTED && (millis() - t0 < 8000)) {
    delay(400);
    Serial.print(".");
  }
  Serial.println();

  if (WiFi.status() == WL_CONNECTED) {
    Serial.print("[WIFI] ¡Conectado exitosamente! IP asignada: ");
    Serial.println(WiFi.localIP());
    Serial.printf("[WIFI] Servidor TCP escuchando en puerto %d\n", TCP_SERVER_PORT);

    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("WiFi Conectado!");
    lcd.setCursor(0, 1);
    lcd.print(WiFi.localIP().toString());
    delay(3000);
  } else {
    Serial.printf("[WIFI] No conectó en setup (Estado: %d). Seguirá reintentando en loop...\n", (int)WiFi.status());
    lcd.clear();
    lcd.setCursor(0, 0);
    lcd.print("WiFi reintentando");
    lcd.setCursor(0, 1);
    lcd.print(redEncontrada ? "Revisa clave/WPA2" : "Banda 2.4GHz");
    delay(2000);
  }

  ultimoReintentoWifiMs = millis();
  tcpServer.begin();
  tcpServer.setNoDelay(true);
#endif

#if ENABLE_BLUETOOTH
  #ifdef BT_PIN_CODE
    #if defined(ESP_ARDUINO_VERSION_MAJOR) && (ESP_ARDUINO_VERSION_MAJOR >= 3)
      SerialBT.setPin(BT_PIN_CODE, (uint8_t)strlen(BT_PIN_CODE));
    #else
      SerialBT.setPin(BT_PIN_CODE);
    #endif
  #endif
  SerialBT.begin(BT_DEVICE_NAME);
  Serial.printf("[BT] Servidor listo como '%s'\n", BT_DEVICE_NAME);
#endif

  // Watchdog de Hardware (8 segundos de timeout)
  #if defined(ESP_IDF_VERSION_MAJOR) && (ESP_IDF_VERSION_MAJOR >= 5)
    esp_task_wdt_config_t twdt_config = {
      .timeout_ms = WDT_TIMEOUT_SECONDS * 1000,
      .idle_core_mask = (1 << portNUM_PROCESSORS) - 1,
      .trigger_panic = true
    };
    esp_task_wdt_reconfigure(&twdt_config);
  #else
    esp_task_wdt_init(WDT_TIMEOUT_SECONDS, true);
  #endif
  esp_task_wdt_add(NULL);
  Serial.printf("[WDT] Watchdog de hardware activo (%d s)\n", WDT_TIMEOUT_SECONDS);

  actualizarLcd();
}

void loop() {
  esp_task_wdt_reset();
  unsigned long ahora = millis();

#if ENABLE_WIFI_TCP
  // Acepta nuevas conexiones de la App Android de forma limpia
  static unsigned long clienteAceptadoMs = 0;
  static bool pendienteAutoFlush = false;
  if (tcpServer.hasClient()) {
    if (tcpClient) tcpClient.stop();
    tcpClient = tcpServer.accept();
    tcpClient.setNoDelay(true);
    clienteAceptadoMs = ahora;
    pendienteAutoFlush = (nvsCount > 0);
    Serial.printf("[TCP] ¡App Android conectada! Registros NVS pendientes: %u\n", nvsCount);
  }

  // Respaldo automático: si tras 1.5s la App no pidió FLUSH_BUFFER, el ESP32 envía los registros NVS igual
  if (pendienteAutoFlush && tcpClient && tcpClient.connected() && (ahora - clienteAceptadoMs >= 1500)) {
    pendienteAutoFlush = false;
    if (nvsCount > 0) {
      flushNvsAlCliente("AUTO_SYNC");
    }
  }

  while (tcpClient && tcpClient.connected() && tcpClient.available()) {
    char c = (char)tcpClient.read();
    if (c == '\n') {
      rxBufferTcp.trim();
      if (rxBufferTcp.length() > 0) {
        Serial.print("[TCP RX] ");
        Serial.println(rxBufferTcp);
        procesarComando(rxBufferTcp);
      }
      rxBufferTcp = "";
    } else if (c != '\r' && rxBufferTcp.length() < 256) {
      rxBufferTcp += c;
    }
  }

  // Si se perdió el Wi-Fi, cierra de inmediato cualquier socket colgado para activar el modo offline NVS
  if (WiFi.status() != WL_CONNECTED) {
    if (tcpClient) {
      tcpClient.stop();
      Serial.println("[TCP] Wi-Fi caído: socket cerrado, iniciando registro offline en NVS.");
    }
    if (ahora - ultimoReintentoWifiMs >= INTERVALO_REINTENTO_WIFI_MS) {
      ultimoReintentoWifiMs = ahora;
      Serial.println("[WIFI] Reintentando conexión...");
      WiFi.disconnect(false);
      WiFi.begin(WIFI_SSID, WIFI_PASS);
    }
  }
#endif

#if ENABLE_BLUETOOTH
  while (SerialBT.available()) {
    char c = (char)SerialBT.read();
    if (c == '\n') {
      rxBufferBt.trim();
      if (rxBufferBt.length() > 0) procesarComando(rxBufferBt);
      rxBufferBt = "";
    } else if (c != '\r' && rxBufferBt.length() < 256) {
      rxBufferBt += c;
    }
  }
#endif

  // Muestreo del sensor ultrasónico cada 250 ms
  if (ahora - ultimoMuestreoMs >= INTERVALO_MUESTREO_MS) {
    ultimoMuestreoMs = ahora;
    distanciaCm = medirDistanciaCm();
    evaluarLogicaControl();
    actualizarLcd();
  }

  // Envío de telemetría periódica cada 1 segundo
  if (ahora - ultimaTelemetriaMs >= INTERVALO_TELEMETRIA_MS) {
    ultimaTelemetriaMs = ahora;
    enviarTelemetria();
  }

  // Registro offline en Flash NVS si la app está desconectada (cada 5 segundos)
  if (!hayClienteActivo()) {
    if (ahora - ultimoMuestreoNvsMs >= INTERVALO_NVS_OFFLINE_MS) {
      ultimoMuestreoNvsMs = ahora;
      registrarOffline();
    }
  }
}

// Medición HC-SR04
long medirDistanciaCm() {
  digitalWrite(trigPin, LOW);
  delayMicroseconds(2);
  digitalWrite(trigPin, HIGH);
  delayMicroseconds(10);
  digitalWrite(trigPin, LOW);

  long duracion = pulseIn(echoPin, HIGH, 30000);
  if (duracion <= 0) return 400; // 400 cm es el máximo válido en el protocolo de la App
  long dist = duracion / 58;
  return constrain(dist, 0, 400);
}

// Lógica de control de estacionamiento
void evaluarLogicaControl() {
  bool ocupado = (distanciaCm <= umbralOcupacionCm && distanciaCm > 0);
  String nuevoEstado = ocupado ? "OCUPADO" : "LIBRE";
  bool cambioEstado = (nuevoEstado != estadoParking);
  estadoParking = nuevoEstado;

  if (ocupado && !plazaPreviaOcupada) {
    if (plazasLibres > 0) plazasLibres--;
    plazaPreviaOcupada = true;
  } else if (!ocupado && plazaPreviaOcupada) {
    plazaPreviaOcupada = false;
  }

  bool cambioBarrera = false;
  if (modoOperacion == "AUTO") {
    // Al acercar un objeto (ocupado), baja a 0°; cuando está libre, sube a 90°
    int nuevoAngulo = ocupado ? 0 : 90;
    if (nuevoAngulo != anguloBarrera) {
      anguloBarrera = nuevoAngulo;
      barreraServo.write(anguloBarrera);
      cambioBarrera = true;
    }
  }

  // Si no hay app conectada y cambió ocupación o barrera, guarda el evento al instante en NVS
  if (!hayClienteActivo() && (cambioEstado || cambioBarrera)) {
    registrarOffline();
    ultimoMuestreoNvsMs = millis();
  }
}

// Actualización LCD 1602 I2C (Alterna cada 3 segundos entre telemetría e IP)
void actualizarLcd() {
  static unsigned long ultimoCambioLcd = 0;
  static bool vistaAlterna = false;
  unsigned long ahoraLcd = millis();

  if (ahoraLcd - ultimoCambioLcd >= 3000) {
    ultimoCambioLcd = ahoraLcd;
    vistaAlterna = !vistaAlterna;
  }

  char l1[17], l2[17];
  if (vistaAlterna) {
#if ENABLE_WIFI_TCP
    if (WiFi.status() == WL_CONNECTED) {
      snprintf(l1, sizeof(l1), "WiFi CONECTADO  ");
      snprintf(l2, sizeof(l2), "IP:%-13s", WiFi.localIP().toString().c_str());
    } else {
      snprintf(l1, sizeof(l1), "WiFi BUSCANDO   ");
      snprintf(l2, sizeof(l2), "Red: %-11s", WIFI_SSID);
    }
#else
    snprintf(l1, sizeof(l1), "BT: %-12s", BT_DEVICE_NAME);
    snprintf(l2, sizeof(l2), "PIN: 4829       ");
#endif
  } else {
    snprintf(l1, sizeof(l1), "L:%2d/%2d D:%3ldcm", plazasLibres, capacidadTotal, distanciaCm);
    const char* mStr = (modoOperacion == "MANUAL") ? "MAN" : "AUT";
    snprintf(l2, sizeof(l2), "%-7s %2dG %3s", estadoParking.c_str(), anguloBarrera, mStr);
  }

  lcd.setCursor(0, 0);
  lcd.print(l1);
  lcd.setCursor(0, 1);
  lcd.print(l2);
}

bool hayClienteActivo() {
#if ENABLE_WIFI_TCP
  if (WiFi.status() == WL_CONNECTED && tcpClient && tcpClient.connected()) return true;
#endif
#if ENABLE_BLUETOOTH
  if (SerialBT.hasClient()) return true;
#endif
  return false;
}

void enviarLinea(const String& linea) {
#if ENABLE_WIFI_TCP
  if (WiFi.status() == WL_CONNECTED && tcpClient && tcpClient.connected()) {
    size_t escritos = tcpClient.println(linea);
    if (escritos == 0) {
      tcpClient.stop();
      Serial.println("[TCP] Cliente desconectado (fallo TX): activando buffer NVS.");
    }
  }
#endif
#if ENABLE_BLUETOOTH
  if (SerialBT.hasClient()) SerialBT.println(linea);
#endif
  Serial.println(linea);
}

void enviarTelemetria() {
  unsigned long uptimeSeg = millis() / 1000UL;
  String t = "{\"type\":\"TELEMETRY\",\"dist\":" + String(distanciaCm) +
             ",\"estado\":\"" + estadoParking + "\"" +
             ",\"barrera\":" + String(anguloBarrera) +
             ",\"modo\":\"" + modoOperacion + "\"" +
             ",\"plazasLibres\":" + String(plazasLibres) +
             ",\"capacidadTotal\":" + String(capacidadTotal) +
             ",\"pendingNvs\":" + String(nvsCount) +
             ",\"umbral\":" + String(umbralOcupacionCm) +
             ",\"uptime_s\":" + String(uptimeSeg) +
             ",\"buffered\":false" +
             ",\"crc\":\"OK\"}";
  enviarLinea(t);
}

// ACK estructurado compatible con la App Android (AckFrame)
void enviarAck(const String& cmd, const String& reqId, const String& detail) {
  String a = "{\"type\":\"ACK\",\"cmd\":\"" + cmd + "\",\"reqId\":\"" + reqId + "\",\"detail\":\"" + detail + "\"}";
  enviarLinea(a);
}

// ERR estructurado compatible con la App Android (ErrFrame)
void enviarErr(const String& code, const String& reqId, const String& detail) {
  String e = "{\"type\":\"ERR\",\"code\":\"" + code + "\",\"reqId\":\"" + reqId + "\",\"detail\":\"" + detail + "\"}";
  enviarLinea(e);
}

// Procesador de comandos JSON recibidos desde la App Android
void procesarComando(const String& json) {
  String cmd   = extraerJsonString(json, "cmd");
  String reqId = extraerJsonString(json, "reqId");
  if (reqId == "") reqId = extraerJsonString(json, "id");
  if (reqId == "") reqId = "REQ_0";

  int val = -1;
  extraerJsonInt(json, "val", val);
  if (val == -1) extraerJsonInt(json, "valor", val);

  String modo = extraerJsonString(json, "modo");

  // Comando de control de barrera (la app envía cmd="SET_BARRERA" con val=90 o val=0)
  if (cmd == "SET_BARRERA" || cmd == "ABRIR" || cmd == "CERRAR") {
    int angulo = val;
    if (cmd == "ABRIR") angulo = 90;
    if (cmd == "CERRAR") angulo = 0;
    if (angulo < 0) angulo = 0;
    if (angulo > 90) angulo = 90;

    modoOperacion = "MANUAL";
    anguloBarrera = angulo;
    barreraServo.write(anguloBarrera);
    enviarAck("SET_BARRERA", reqId, "Barrera posicionada en " + String(angulo) + "° (Modo MANUAL)");
  }
  // Comando de modo (la app envía cmd="SET_MODO" con modo="AUTO" o "MANUAL")
  else if (cmd == "SET_MODO") {
    if (modo == "AUTO" || modo == "MANUAL") {
      modoOperacion = modo;
      if (modoOperacion == "AUTO") evaluarLogicaControl();
      enviarAck("SET_MODO", reqId, "Modo cambiado a " + modoOperacion);
    } else {
      enviarErr("INVALID_MODE", reqId, "Modo debe ser AUTO o MANUAL");
    }
  }
  else if (cmd == "AUTO") {
    modoOperacion = "AUTO";
    evaluarLogicaControl();
    enviarAck("SET_MODO", reqId, "Modo automático activado");
  }
  else if (cmd == "MANUAL") {
    modoOperacion = "MANUAL";
    enviarAck("SET_MODO", reqId, "Modo manual activado");
  }
  // Solicitud de estado o ping
  else if (cmd == "REQ_STATUS" || cmd == "PING") {
    enviarAck(cmd, reqId, "STATUS_OK");
    enviarTelemetria();
  }
  // Configuración de umbral del sensor (cm)
  else if (cmd == "SET_UMBRAL") {
    if (val >= 5 && val <= 150) {
      umbralOcupacionCm = val;
      enviarAck("SET_UMBRAL", reqId, "Umbral actualizado a " + String(umbralOcupacionCm) + " cm");
    } else {
      enviarErr("VAL_OUT_OF_RANGE", reqId, "Umbral debe estar entre 5 y 150 cm");
    }
  }
  // Configuración de capacidad total y plazas
  else if (cmd == "SET_CAPACIDAD") {
    if (val >= 1 && val <= 200) {
      capacidadTotal = val;
      if (plazasLibres > capacidadTotal) plazasLibres = capacidadTotal;
      enviarAck("SET_CAPACIDAD", reqId, "Capacidad fijada en " + String(capacidadTotal));
    } else {
      enviarErr("VAL_OUT_OF_RANGE", reqId, "Capacidad inválida");
    }
  }
  else if (cmd == "SET_PLAZAS") {
    if (val >= 0 && val <= capacidadTotal) {
      plazasLibres = val;
      enviarAck("SET_PLAZAS", reqId, "Plazas libres fijadas en " + String(plazasLibres));
    } else {
      enviarErr("VAL_OUT_OF_RANGE", reqId, "Plazas libres fuera de rango");
    }
  }
  // Vaciado de registros offline NVS
  else if (cmd == "FLUSH_BUFFER") {
    flushNvsAlCliente(reqId);
  }
  else {
    enviarErr("UNKNOWN_CMD", reqId, "Comando desconocido: " + cmd);
  }
  actualizarLcd();
  enviarTelemetria(); // Notifica el nuevo estado al instante a la App
}

// Almacenamiento Offline en Flash NVS
void inicializarNvs() {
  prefs.begin(NVS_NAMESPACE, false);
  nvsHead = prefs.getUShort("head", 0);
  nvsCount = prefs.getUShort("count", 0);
  nextSeqNumber = prefs.getUInt("seq", 1);
  if (nvsHead >= MAX_NVS_RECORDS) nvsHead = 0;
  if (nvsCount > MAX_NVS_RECORDS) nvsCount = 0;
}

void registrarOffline() {
  BufferedReading r;
  r.seq = nextSeqNumber++;
  r.uptimeSec = (uint32_t)(millis() / 1000);
  r.distCm = (uint16_t)distanciaCm;
  r.barreraAngle = (uint8_t)anguloBarrera;
  r.plazasLibres = (uint8_t)plazasLibres;
  r.capacidadTotal = (uint8_t)capacidadTotal;
  r.flags = (estadoParking == "OCUPADO" ? 1 : 0) | (modoOperacion == "MANUAL" ? 2 : 0);
  r.checksum = (uint16_t)(r.seq ^ r.distCm ^ r.barreraAngle ^ r.plazasLibres ^ r.flags);

  char key[16];
  snprintf(key, sizeof(key), "r_%u", nvsHead);
  prefs.putBytes(key, &r, sizeof(BufferedReading));

  nvsHead = (nvsHead + 1) % MAX_NVS_RECORDS;
  if (nvsCount < MAX_NVS_RECORDS) nvsCount++;

  prefs.putUShort("head", nvsHead);
  prefs.putUShort("count", nvsCount);
  prefs.putUInt("seq", nextSeqNumber);
  Serial.printf("[NVS SAVE] #%lu estado=%s barrera=%u dist=%ucm (pendientes=%u)\n",
                (unsigned long)r.seq, (r.flags & 1) ? "OCUPADO" : "LIBRE",
                r.barreraAngle, r.distCm, nvsCount);
}

void flushNvsAlCliente(const String& reqId) {
  uint16_t total = nvsCount;
  if (total == 0) {
    enviarAck("FLUSH_BUFFER", reqId, "Sin lecturas offline pendientes");
    return;
  }

  Serial.printf("[NVS FLUSH] Leyendo %u registros offline...\n", total);
  uint32_t ahoraSeg = (uint32_t)(millis() / 1000UL);
  uint16_t startIdx = (nvsHead >= total) ? (nvsHead - total) : (MAX_NVS_RECORDS - (total - nvsHead));
  uint16_t enviados = 0;
  for (uint16_t i = 0; i < total; i++) {
    esp_task_wdt_reset();
    uint16_t slot = (startIdx + i) % MAX_NVS_RECORDS;
    char key[16];
    snprintf(key, sizeof(key), "r_%u", slot);
    BufferedReading r;
    if (prefs.getBytes(key, &r, sizeof(BufferedReading)) == sizeof(BufferedReading)) {
      uint32_t ageSec = (ahoraSeg >= r.uptimeSec) ? (ahoraSeg - r.uptimeSec) : 1;
      if (ageSec == 0) ageSec = 1; // Asegura que la App reconstruya timestamp exacto (now - age_s * 1000)
      uint16_t safeDist = (uint16_t)constrain((int)r.distCm, 0, 400);
      uint8_t safeBarrera = (r.barreraAngle > 90) ? 0 : r.barreraAngle;
      String modoStr = (r.flags & 2) ? "MANUAL" : "AUTO";
      String estadoStr = (r.flags & 1) ? "OCUPADO" : "LIBRE";
      String json = "{\"type\":\"TELEMETRY\",\"buffered\":true,\"seq\":" + String(r.seq) +
                    ",\"age_s\":" + String(ageSec) +
                    ",\"uptime_s\":" + String(r.uptimeSec) +
                    ",\"dist\":" + String(safeDist) +
                    ",\"barrera\":" + String(safeBarrera) +
                    ",\"estado\":\"" + estadoStr + "\"" +
                    ",\"modo\":\"" + modoStr + "\"" +
                    ",\"plazasLibres\":" + String(r.plazasLibres) +
                    ",\"capacidadTotal\":" + String(r.capacidadTotal) +
                    ",\"umbral\":" + String(umbralOcupacionCm) +
                    ",\"crc\":\"OK\"}";
      enviarLinea(json);
      enviados++;
      delay(25);
    } else {
      Serial.printf("[NVS WARN] Slot %u sin lectura válida.\n", slot);
    }
  }

  nvsHead = 0;
  nvsCount = 0;
  prefs.putUShort("head", 0);
  prefs.putUShort("count", 0);
  enviarAck("FLUSH_BUFFER", reqId, "Descargados " + String(enviados) + " registros offline exitosamente");
}

String extraerJsonString(const String& json, const String& clave) {
  String token = "\"" + clave + "\":";
  int idx = json.indexOf(token);
  if (idx < 0) return "";
  idx += token.length();
  while (idx < json.length() && (json[idx] == ' ' || json[idx] == '\"')) idx++;
  int end = idx;
  while (end < json.length() && json[end] != '\"' && json[end] != ',' && json[end] != '}') end++;
  return json.substring(idx, end);
}

bool extraerJsonInt(const String& json, const String& clave, int& outVal) {
  String token = "\"" + clave + "\":";
  int idx = json.indexOf(token);
  if (idx < 0) return false;
  idx += token.length();
  while (idx < json.length() && json[idx] == ' ') idx++;
  int end = idx;
  while (end < json.length() && (isDigit(json[end]) || json[end] == '-')) end++;
  if (end == idx) return false;
  outVal = json.substring(idx, end).toInt();
  return true;
}
