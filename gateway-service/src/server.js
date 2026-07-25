const createApp = require("./app");
const { port } = require("./config");

const app = createApp();

app.listen(port, () => {
  console.log(`gateway-service listening on port ${port}`);
});
