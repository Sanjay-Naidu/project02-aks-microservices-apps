# gateway-service — multi-stage build
# Author: Sanjay Naidu (github.com/Sanjay-Naidu/project02-aks-microservices-apps)

FROM node:20-alpine AS build
WORKDIR /build
COPY package.json package-lock.json* ./
RUN npm install --omit=dev

FROM node:20-alpine
WORKDIR /app
RUN addgroup -S node-app && adduser -S node-app -G node-app
COPY --from=build /build/node_modules ./node_modules
COPY package.json ./
COPY src ./src
USER node-app
EXPOSE 8080
CMD ["node", "src/server.js"]
