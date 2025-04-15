import express from 'express';
import cors from 'cors';
import { connectDB } from './config/database';
import profileRoutes from './routes/profile';

const app = express();
const port = process.env.PORT || 3001;

// Middleware
app.use(cors());
app.use(express.json());

// Rotas
app.use('/api/profile', profileRoutes);

// Rota de exemplo
app.get('/api/hello', (req, res) => {
  res.json({ message: 'Olá do backend!' });
});

// Conectar ao MongoDB e iniciar servidor
connectDB().then(() => {
  app.listen(port, () => {
    console.log(`Servidor backend rodando em http://localhost:${port}`);
  });
}); 