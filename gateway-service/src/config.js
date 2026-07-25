module.exports = {
  ordersServiceUrl: process.env.ORDERS_SERVICE_URL || "http://localhost:8081",
  inventoryServiceUrl: process.env.INVENTORY_SERVICE_URL || "http://localhost:8082",
  port: process.env.PORT || 8080,
};
