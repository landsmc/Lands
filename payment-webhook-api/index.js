const express = require("express");
const bodyParser = require("body-parser");

const https = require('https')
const fs = require('fs');

const app = express();
const PORT = 1111

app.use(bodyParser.json());

const options = {
    key: fs.readFileSync('./key.pem'),
    cert: fs.readFileSync('./cert.pem'),
};

// Recebendo webhook do Mercado Pago
app.post('/mercadopago/webhook', (req, res) => {
    console.log('[Webhook] Pagamento recebido!');

    console.log('Corpo:');
    console.log(req.body);

    console.log('Cabeçalhos:');
    console.log(req.headers);

    res.sendStatus(200);
})

// Teste para ver se a API está rodando
app.get("/", (req, res) => {
    res.send("🚀 API MercadoPago rodando no Pterodactyl!");
});

// Inicia o servidor
app.listen(PORT, () => {
    console.log(`🔥 API rodando na porta ${PORT}`);
});

https.createServer(options, app).listen(1111, () => {
    console.log('Servidor rodando com HTTPS na porta 8080');
});