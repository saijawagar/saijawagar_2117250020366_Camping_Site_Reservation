# Beginner guide: Docker, GitHub and GitHub Pages

## The big picture (a restaurant story)
- Your code is the recipe.
- GitHub is the recipe book. It stores your code online. It does not run anything.
- Docker is the kitchen. It runs your server and database in sealed boxes called containers.
- GitHub Pages is the shop window. It shows your web page to the world. It can only show web pages, so it cannot run Java or MySQL.
- ngrok or Cloudflare Tunnel is the delivery door. It lets the shop window reach the kitchen on your laptop.

Flow: ESP32 -> your laptop (Docker kitchen) <- tunnel <- GitHub Pages page

## Words you will see
- Image: the frozen recipe pack for a container.
- Container: a running copy of an image.
- docker compose: starts several containers together using docker-compose.yml.
- Repository (repo): a project folder on GitHub.
- Commit: a saved snapshot of your files.
- Push: send your commits to GitHub.

## Part 1: Open the folder in Antigravity
1. Extract the zip. Open the folder so you see docker-compose.yml, src, docs and esp32 directly inside it.
2. In Antigravity choose File, then Open Folder, and pick that folder.
3. Open a terminal: Terminal, then New Terminal. All commands below are typed there.

## Part 2: Run it with Docker
1. Open Docker Desktop and wait until it says Engine running.
2. In the terminal run: docker compose up -d --build
3. Wait 2 to 5 minutes. Check: docker compose ps -a
4. Open http://localhost:8080/status (you should see ACTIVE) and http://localhost:8081 (your page).
5. To stop: docker compose down. To reset the database: docker compose down -v

If MySQL is slow or stuck, use the quick test version instead:
docker compose -f docker-compose.memory.yml up -d --build

## Part 3 (optional): Push the server image to Docker Hub
Docker Hub is like GitHub but for images.
1. Make a free account at hub.docker.com and sign in to Docker Desktop.
2. docker login
3. docker tag pro-app YOURDOCKERNAME/camping-server:1.0
   (if the image has another name, find it with: docker images)
4. docker push YOURDOCKERNAME/camping-server:1.0

## Part 4: Put the code on GitHub
1. Install Git from git-scm.com (keep the default options). Restart Antigravity.
2. Make a free account at github.com.
3. On GitHub click the + at the top right, then New repository. Name it (for example SaiJawagar_2117250020366_CampingReservation_GitHub.io), choose Public, do not tick any extra boxes, click Create repository.
4. In the Antigravity terminal run these one by one (replace the last link with the link GitHub shows you):
   git config --global user.name "Your Name"
   git config --global user.email "you@example.com"
   git init
   git add .
   git commit -m "Camping site reservation system"
   git branch -M main
   git remote add origin https://github.com/YOURUSERNAME/YOURREPO.git
   git push -u origin main
5. A browser window asks you to sign in to GitHub. Allow it. Refresh the repo page and you will see your files.
6. The file .env (your password) is ignored by git on purpose. Check that it is not on GitHub.

## Part 5: Make the GitHub page (github.io)
1. On your repo page open Settings, then Pages.
2. Under Build and deployment choose Deploy from a branch. Pick main and the folder /docs, then Save.
3. Wait 1 to 2 minutes. The page shows a link like https://YOURUSERNAME.github.io/YOURREPO/
4. Open it. At first it says OFFLINE because it cannot see your laptop yet.

## Part 6: Connect the dashboard to your Docker server
1. Install Cloudflare Tunnel: in a new terminal run: winget install Cloudflare.cloudflared (restart the terminal after).
2. Run: cloudflared tunnel --url http://localhost:8080
3. It prints a link ending in trycloudflare.com. Copy it.
4. Quick way: open your github.io page, open Server settings, paste the link and click Save. It is remembered in that browser only.
5. Permanent way (so everyone who opens the github.io link sees live data): open docs/config.js and replace the address with the tunnel link, then run:
   git add .
   git commit -m "Update server link"
   git push
   Wait 1 minute and refresh the github.io page.
6. The tunnel link changes every time you restart the tunnel, so repeat step 5 before each demo. Keep Docker and the tunnel running during the demo.

(ngrok also works: ngrok http 8080.)

## Part 7: ESP32
1. Open esp32/camping_esp32/camping_esp32.ino.
2. Set WIFI_SSID, WIFI_PASS and SERVER. In a terminal run ipconfig and use the IPv4 Address, for example http://192.168.1.10:8080.
3. Upload from the Arduino IDE. The laptop and ESP32 must be on the same 2.4 GHz WiFi. Allow port 8080 in Windows Firewall if needed.

## Quick fixes
- docker command not found: open Docker Desktop first, then reopen the terminal.
- Port already in use: close the other program, or run docker compose down and try again.
- Page says OFFLINE: check that Docker is running and the tunnel link is pasted correctly.
- git push asks for a password: sign in through the browser window, or use a GitHub personal access token.
