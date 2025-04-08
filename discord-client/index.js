require('dotenv').config()

const App = require('./src/App')

const app = new App()

app.ok(process.env.ACCESS_TOKEN)