// ============================================================
// CRYOMETRIC - MICROCONTROLLER
// BY: ALEX
// ============================================================

#include <WiFi.h>
#include <PubSubClient.h>
#include <DHTesp.h>
#include <time.h>

#define DHT_PIN 15
#define POT_PIN 34

const char* WIFI_SSID = "Wokwi-GUEST";
const char* WIFI_PASSWORD = "";

const char* MQTT_BROKER = "";
const int MQTT_PORT = ;
const char* MQTT_TOPIC = "";

const float MAX_POWER_KW = 3.5;

const unsigned long PUBLISH_INTERVAL = 10000;
unsigned long lastPublish = 0;

// ============================================================
// CONFIGURACIÓN DE CÁMARAS
// ============================================================

struct CameraConfig {
  const char* id;
  int idSensor;
  float baseTemperature;
  float baseConsumption;
  bool physical;
};

CameraConfig cameras[] = {

  // Cámara Principal 01
  { "44444444-4444-4444-4444-444444444444", 1, 0.0, 0.0, true },

  // Cámara Principal 02
  { "55555555-5555-5555-5555-555555555555", 3, 2.5, 1.3, false },

  // Túnel de Enfriamiento A
  { "66666666-6666-6666-6666-666666666666", 4, -5.0, 2.5, false },

  // Cámara Principal 05
  { "53518d1e-4b7e-4b4e-bdc2-b10a1240b7c2", 5, -18.0, 2.5, false }

};

const int NUM_CAMERAS = sizeof(cameras) / sizeof(cameras[0]);

// ============================================================
// OBJETOS
// ============================================================

DHTesp dhtSensor;
WiFiClient wifiClient;
PubSubClient mqttClient(wifiClient);

// ============================================================
// WIFI
// ============================================================

void connectWiFi() {
  WiFi.begin(WIFI_SSID, WIFI_PASSWORD, 6);

  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
  }

  Serial.println("WiFi conectado");
}

// ============================================================
// MQTT
// ============================================================

void connectMQTT() {
  while (!mqttClient.connected()) {
    Serial.print("Conectando a MQTT... ");

    String clientId =
      "cryometric-" +
      String((uint32_t)ESP.getEfuseMac(), HEX) +
      "-" +
      String(random(1000, 9999));

    if (mqttClient.connect(clientId.c_str())) {
      Serial.println("CONECTADO");
    } else {
      Serial.print("ERROR - state=");
      Serial.println(mqttClient.state());
      delay(3000);
    }
  }
}

// ============================================================
// TIMESTAMP
// ============================================================

String getTimestamp() {
  struct tm timeinfo;

  if (!getLocalTime(&timeinfo)) {
    return "";
  }

  char buffer[30];
  strftime(
    buffer,
    sizeof(buffer),
    "%Y-%m-%dT%H:%M:%SZ",
    &timeinfo
  );

  return String(buffer);
}

// ============================================================
// RUIDO DE SIMULACIÓN
// ============================================================

float temperatureNoise() {
  return random(-40, 41) / 100.0;
}

float consumptionNoise() {
  return random(-20, 21) / 100.0;
}

// ============================================================
// PUBLICAR UNA CÁMARA
// ============================================================

void publishCamera(
  const char* id,
  float temperature,
  float consumption,
  const String& timestamp
) {
  String json = "{";

  json += "\"id_chamber\":\"";
  json += id;
  json += "\",";

  json += "\"temperature\":";
  json += String(temperature, 2);
  json += ",";

  json += "\"consumption_kw\":";
  json += String(consumption, 2);
  json += ",";

  json += "\"timestamp\":\"";
  json += timestamp;
  json += "\"";

  json += "}";

  bool published = mqttClient.publish(
    MQTT_TOPIC,
    json.c_str()
  );

  if (published) {
    Serial.println(json);
  } else {
    Serial.println("Error publicando MQTT");
  }
}

// PUBLICAR TELEMETRÍA

void publishTelemetry() {
  String timestamp = getTimestamp();

  if (timestamp == "") {
    Serial.println("Timestamp no disponible");
    return;
  }

  TempAndHumidity physicalData =
    dhtSensor.getTempAndHumidity();

  if (isnan(physicalData.temperature)) {
    Serial.println("Error DHT22");
    return;
  }

  int adcValue = analogRead(POT_PIN);

  float physicalConsumption =
    (adcValue / 4095.0) * MAX_POWER_KW;

  for (int i = 0; i < NUM_CAMERAS; i++) {
    float temperature;
    float consumption;

    if (cameras[i].physical) {
      temperature = physicalData.temperature;
      consumption = physicalConsumption;
    } else {
      temperature =
        cameras[i].baseTemperature +
        temperatureNoise();

      consumption =
        cameras[i].baseConsumption +
        consumptionNoise();
    }

    publishCamera(
      cameras[i].id,
      temperature,
      consumption,
      timestamp
    );
  }

  Serial.println("==============================");
  Serial.print(NUM_CAMERAS);
  Serial.println(" CAMARAS PUBLICADAS");
  Serial.println("==============================");
}

// SETUP

void setup() {
  Serial.begin(115200);

  dhtSensor.setup(
    DHT_PIN,
    DHTesp::DHT22
  );

  pinMode(POT_PIN, INPUT);

  randomSeed(esp_random());

  connectWiFi();

  configTime(
    0,
    0,
    "pool.ntp.org"
  );

  mqttClient.setServer(
    MQTT_BROKER,
    MQTT_PORT
  );

  connectMQTT();

  Serial.println("CryoMetric listo");
}

// LOOP PRINCIPAL

void loop() {
  if (WiFi.status() != WL_CONNECTED) {
    connectWiFi();
  }

  if (!mqttClient.connected()) {
    connectMQTT();
  }

  mqttClient.loop();

  if (millis() - lastPublish >= PUBLISH_INTERVAL) {
    lastPublish = millis();
    publishTelemetry();
  }
}
