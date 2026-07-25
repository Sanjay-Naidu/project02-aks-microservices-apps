const express = require("express");
const axios = require("axios");
const { ordersServiceUrl, inventoryServiceUrl } = require("../config");

const router = express.Router();

// Orchestrates two downstream services: reserve stock in inventory-service,
// then create the order in orders-service. This is a simplified saga —
// a real system would compensate (release the reservation) if order
// creation failed after the reserve succeeded; omitted here to keep the
// demo focused on the gateway/service-to-service pattern itself.
router.post("/", async (req, res) => {
  const { customerName, productId, quantity } = req.body;

  if (!customerName || !productId || !quantity || quantity < 1) {
    return res.status(400).json({ error: "customerName, productId and quantity (>=1) are required" });
  }

  try {
    await axios.post(`${inventoryServiceUrl}/api/products/${productId}/reserve`, null, {
      params: { quantity },
    });
  } catch (err) {
    if (err.response?.status === 409) {
      return res.status(409).json({ error: "insufficient stock", details: err.response.data });
    }
    if (err.response?.status === 404) {
      return res.status(404).json({ error: "product not found" });
    }
    return res.status(502).json({ error: "inventory-service unavailable" });
  }

  try {
    const { data } = await axios.post(`${ordersServiceUrl}/api/orders`, {
      customerName,
      productId,
      quantity,
    });
    res.status(201).json(data);
  } catch (err) {
    res.status(err.response?.status || 502).json({ error: "orders-service unavailable" });
  }
});

module.exports = router;
