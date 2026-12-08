#include <WiFi.h>
#include <HTTPClient.h>
#include <Wire.h>
#include <Adafruit_GFX.h>
#include <Adafruit_SSD1306.h>
#include <DHT.h>

const char* WIFI_SSID = "YOUR_WIFI_NAME";
const char* WIFI_PASS = "YOUR_WIFI_PASSWORD";
const char* SERVER = "http://192.168.1.10:8080";

#define DHT_PIN 15
#define RAIN_PIN 34
#define GREEN_LED 25
#define RED_LED 26
#define BUZZER 13

Adafruit_SSD1306 oled(128, 64, &Wire, -1);
DHT dht(DHT_PIN, DHT11);

String status = "WAIT";
String lastStatus = "";
float lastTemp = 0;
float lastHum = 0;
int lastRain = 0;
unsigned long lastWeather = 0;
unsigned long lastWifiTry = 0;

void beep(int ms) {
  digitalWrite(BUZZER, HIGH);
  delay(ms);
  digitalWrite(BUZZER, LOW);
}

void beepTimes(int n) {
  for (int i = 0; i < n; i++) {
    beep(150);
    delay(150);
  }
}

void showScreen(String a, String b, String c) {
  oled.clearDisplay();
  oled.setTextSize(2);
  oled.setCursor(0, 0);
  oled.println(a);
  oled.setTextSize(1);
  oled.println();
  oled.println(b);
  oled.println(c);
  oled.display();
}

void showMain() {
  oled.clearDisplay();
  oled.setTextSize(2);
  oled.setCursor(0, 0);
  oled.println(status);
  oled.setTextSize(1);
  oled.println();
  oled.print("Temp: ");
  oled.print(lastTemp, 1);
  oled.println(" C");
  oled.print("Humidity: ");
  oled.print(lastHum, 0);
  oled.println(" %");
  oled.print("Rain value: ");
  oled.println(lastRain);
  oled.display();
}

void showLeds() {
  digitalWrite(GREEN_LED, status == "ACTIVE" ? HIGH : LOW);
  digitalWrite(RED_LED, status == "PAUSED" ? HIGH : LOW);
}

String httpGet(String path) {
  if (WiFi.status() != WL_CONNECTED) return "";
  HTTPClient http;
  http.begin(String(SERVER) + path);
  http.setTimeout(4000);
  int code = http.GET();
  String body = "";
  if (code > 0) body = http.getString();
  http.end();
  return body;
}

String jsonText(String body, String key) {
  String find = "\"" + key + "\":\"";
  int start = body.indexOf(find);
  if (start < 0) return "";
  start += find.length();
  int end = body.indexOf("\"", start);
  if (end < 0) return "";
  return body.substring(start, end);
}

void checkWeather() {
  float t = dht.readTemperature();
  float h = dht.readHumidity();
  int r = analogRead(RAIN_PIN);
  if (isnan(t) || isnan(h)) {
    Serial.println("DHT11 read failed");
    return;
  }
  lastTemp = t;
  lastHum = h;
  lastRain = r;

  String path = "/weather?t=" + String(t, 1) + "&h=" + String(h, 1) + "&r=" + String(r);
  String body = httpGet(path);
  if (body == "") {
    status = "NO SERVER";
    digitalWrite(GREEN_LED, LOW);
    digitalWrite(RED_LED, LOW);
    showScreen("NO SERVER", "Check WiFi and", "server address");
    return;
  }

  status = jsonText(body, "status");
  if (status != lastStatus) {
    if (status == "PAUSED") beepTimes(2);
    else beep(200);
    lastStatus = status;
  }
  showLeds();
  showMain();
  Serial.println(path + " -> " + status);
}

void connectWifi() {
  WiFi.begin(WIFI_SSID, WIFI_PASS);
  int tries = 0;
  while (WiFi.status() != WL_CONNECTED && tries < 30) {
    delay(500);
    tries++;
  }
}

void setup() {
  Serial.begin(115200);
  pinMode(GREEN_LED, OUTPUT);
  pinMode(RED_LED, OUTPUT);
  pinMode(BUZZER, OUTPUT);

  Wire.begin(21, 22);
  oled.begin(SSD1306_SWITCHCAPVCC, 0x3C);
  oled.setTextColor(SSD1306_WHITE);

  dht.begin();

  showScreen("CAMPING", "Connecting", "to WiFi...");
  connectWifi();

  if (WiFi.status() == WL_CONNECTED) {
    showScreen("WIFI OK", WiFi.localIP().toString(), "");
    Serial.println(WiFi.localIP());
  } else {
    showScreen("WIFI FAIL", "Check name and", "password");
  }
  delay(1500);
  checkWeather();
}

void loop() {
  if (WiFi.status() != WL_CONNECTED && millis() - lastWifiTry > 10000) {
    lastWifiTry = millis();
    WiFi.disconnect();
    connectWifi();
  }

  if (millis() - lastWeather >= 5000) {
    lastWeather = millis();
    checkWeather();
  }
}
