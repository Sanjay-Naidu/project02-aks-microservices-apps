const express = require("express");
const ordersRouter = require("./routes/orders");
const productsRouter = require("./routes/products");
const checkoutRouter = require("./routes/checkout");

function createApp() {
  const app = express();
  app.use(express.json());

  app.get("/health", (req, res) => res.json({ status: "UP" }));

  app.use("/api/orders", ordersRouter);
  app.use("/api/products", productsRouter);
  app.use("/api/checkout", checkoutRouter);

  return app;
}

module.exports = createApp;
