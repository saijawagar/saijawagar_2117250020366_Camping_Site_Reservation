# Camping Site Reservation System

ESP32 + Java + JDBC + MySQL + Docker. Data structure: 2D array (8 campsites x 7 days).

## What each folder is
- src/main/java/campingserver : Java server
- docs : web page (also used for GitHub Pages)
- esp32/camping_esp32 : ESP32 sketch
- init.sql : database tables and sample data
- docker-compose.yml : database + server + web page containers
- docker-compose.memory.yml : same without MySQL (quick test)
- GUIDE.md : beginner guide for Docker, GitHub and GitHub Pages
- SYLLABUS_MAPPING.md : which lab topics are used where

## Run
1. docker compose up -d --build
2. Server: http://localhost:8080/status
3. Web page: http://localhost:8081

## Booking
Open the web page, enter camper name and phone number, pick a campsite and date, and click Book to get a booking ID.

## Weather rules
- PAUSED when temperature is above 38 or below 15, humidity is 85 or more, or rain lasts more than 2 hours.
- ACTIVE again when temperature is 17 to 36, humidity is 80 or less and the rain timer has reset (10 minutes dry).

## Server addresses
- /status  /weather?t=30&h=60&r=4000  /grid  /sites  /book?name=Alex&phone=9876543210&site=1&day=1

## ESP32
Open esp32/camping_esp32/camping_esp32.ino, set WIFI_SSID, WIFI_PASS and SERVER (your laptop address, for example http://192.168.1.10:8080), then upload to an ESP32 Dev Module.
