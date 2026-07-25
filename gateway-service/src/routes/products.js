const express = require("express");
const axios = require("axios");
const { inventoryServiceUrl } = require("../config");

const router = express.Router();

router.get("/", async (req, res) => {
  try {
    const { data } = await axios.get(`${inventoryServiceUrl}/api/products`);
    res.json(data);
  } catch (err) {
    res.status(err.response?.status || 502).json({ error: "inventory-service unavailable" });
  }
});

router.get("/:id", async (req, res) => {
  try {
    const { data } = await axios.get(`${inventoryServiceUrl}/api/products/${req.params.id}`);
    res.json(data);
  } catch (err) {
    res.status(err.response?.status || 502).json({ error: "inventory-service unavailable" });
  }
});

module.exports = router;
