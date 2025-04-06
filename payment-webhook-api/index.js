const https = require("https");
const fs = require("fs");
const express = require("express");

const bodyParser = require("body-parser");

const app = express();
const PORT = 8796; // porta padrão HTTPS

// Caminhos dos certificados (ajuste conforme necessário)
const sslOptions = {
    key: fs.readFileSync("./key.pem"),
    cert: fs.readFileSync("./cert.pem")
};

app.use(bodyParser.json());

// Endpoint do webhook do Mercado Pago
app.post('/mercadopago/webhook', (req, res) => {
    console.log('[Webhook] Pagamento recebido!');
    console.log('Corpo:', req.body);
    console.log('Cabeçalhos:', req.headers);
    res.sendStatus(200);
});

// Rota de teste
app.get("/", (req, res) => {
    res.send("🚀 API MercadoPago rodando com HTTPS!");
});

// Inicia o servidor HTTPS
https.createServer(sslOptions, app).listen(PORT, '0.0.0.0', () => {
    console.log(`🔒 API HTTPS rodando na porta ${PORT}`);
});
