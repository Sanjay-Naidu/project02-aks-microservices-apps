process.env.ORDERS_SERVICE_URL = "http://orders-test";
process.env.INVENTORY_SERVICE_URL = "http://inventory-test";

const request = require("supertest");
const nock = require("nock");
const createApp = require("../src/app");

const app = createApp();

afterEach(() => {
  nock.cleanAll();
});

describe("GET /health", () => {
  it("returns UP", async () => {
    const res = await request(app).get("/health");
    expect(res.status).toBe(200);
    expect(res.body.status).toBe("UP");
  });
});

describe("GET /api/products", () => {
  it("proxies to inventory-service", async () => {
    nock("http://inventory-test").get("/api/products").reply(200, [{ id: 1, name: "Keyboard" }]);

    const res = await request(app).get("/api/products");
    expect(res.status).toBe(200);
    expect(res.body[0].name).toBe("Keyboard");
  });
});

describe("POST /api/checkout", () => {
  it("reserves stock then creates the order", async () => {
    nock("http://inventory-test")
      .post("/api/products/1/reserve")
      .query({ quantity: 2 })
      .reply(200, { id: 1, stockQuantity: 8 });

    nock("http://orders-test")
      .post("/api/orders")
      .reply(201, { id: 10, customerName: "Sanjay", productId: 1, quantity: 2, status: "CREATED" });

    const res = await request(app)
      .post("/api/checkout")
      .send({ customerName: "Sanjay", productId: 1, quantity: 2 });

    expect(res.status).toBe(201);
    expect(res.body.status).toBe("CREATED");
  });

  it("returns 409 when stock is insufficient", async () => {
    nock("http://inventory-test")
      .post("/api/products/1/reserve")
      .query({ quantity: 100 })
      .reply(409, { error: "insufficient stock" });

    const res = await request(app)
      .post("/api/checkout")
      .send({ customerName: "Sanjay", productId: 1, quantity: 100 });

    expect(res.status).toBe(409);
  });

  it("returns 400 when required fields are missing", async () => {
    const res = await request(app).post("/api/checkout").send({ customerName: "Sanjay" });
    expect(res.status).toBe(400);
  });
});
