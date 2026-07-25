const express = require("express");
const axios = require("axios");
const { ordersServiceUrl } = require("../config");

const router = express.Router();

router.get("/", async (req, res) => {
  try {
    const { data } = await axios.get(`${ordersServiceUrl}/api/orders`);
    res.json(data);
  } catch (err) {
    res.status(err.response?.status || 502).json({ error: "orders-service unavailable" });
  }
});

router.get("/:id", async (req, res) => {
  try {
    const { data } = await axios.get(`${ordersServiceUrl}/api/orders/${req.params.id}`);
    res.json(data);
  } catch (err) {
    res.status(err.response?.status || 502).json({ error: "orders-service unavailable" });
  }
});

module.exports = router;
