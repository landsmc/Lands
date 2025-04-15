import express from 'express';
import mongoose from 'mongoose';

const router = express.Router();

router.get('/:name', async (req, res) => {
  try {
    const db = mongoose.connection;
    const profile = await db.collection('profile').findOne({ name: req.params.name });
    
    if (!profile) {
      return res.status(404).json({ message: 'Perfil não encontrado' });
    }

    res.json(profile);
  } catch (error) {
    console.error('Erro ao buscar perfil:', error);
    res.status(500).json({ message: 'Erro interno do servidor' });
  }
});

export default router; 