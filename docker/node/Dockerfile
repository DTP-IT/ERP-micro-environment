# Node 24 for Vite + Vuetify
FROM node:24-alpine
WORKDIR /app

# Optional build-time copy; runtime will bind-mount service folder
COPY . /app

EXPOSE 5173

# Start dev server if a project exists; otherwise idle so container stays healthy
CMD ["sh", "-lc", "if [ -f package.json ]; then npm run dev -- --host; else echo 'No package.json in /app; idling (Option B)'; tail -f /dev/null; fi"]