import { NextPage } from 'next';
import Head from 'next/head';
import { useEffect, useState } from 'react';
import axios from 'axios';
import ProfileCard from '../components/ProfileCard';

const Home: NextPage = () => {
  const [profile, setProfile] = useState<any>(null);
  const [searchName, setSearchName] = useState('');
  const [error, setError] = useState('');

  const fetchProfile = async (name: string) => {
    try {
      const response = await axios.get(`http://localhost:3001/api/profile/${name}`);
      setProfile(response.data);
      setError('');
    } catch (error) {
      setError('Perfil não encontrado');
      setProfile(null);
    }
  };

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    if (searchName.trim()) {
      fetchProfile(searchName);
    }
  };

  return (
    <div className="min-h-screen bg-minecraft-dark">
      <Head>
        <title>Minecraft Server - Perfis</title>
        <meta name="description" content="Perfis do servidor Minecraft" />
        <link rel="icon" href="/favicon.ico" />
      </Head>

      <main className="container mx-auto px-4 py-8">
        <div className="text-center mb-8">
          <h1 className="text-4xl font-minecraft text-minecraft-green mb-4">
            Minecraft Server
          </h1>
          <p className="text-minecraft-gray">
            Busque o perfil de um jogador
          </p>
        </div>

        <form onSubmit={handleSearch} className="max-w-md mx-auto mb-8">
          <div className="flex gap-2">
            <input
              type="text"
              value={searchName}
              onChange={(e) => setSearchName(e.target.value)}
              placeholder="Nome do jogador"
              className="flex-1 bg-minecraft-gray text-white px-4 py-2 rounded focus:outline-none focus:ring-2 focus:ring-minecraft-green"
            />
            <button
              type="submit"
              className="bg-minecraft-green text-minecraft-dark px-4 py-2 rounded font-bold hover:bg-opacity-80 transition-colors"
            >
              Buscar
            </button>
          </div>
        </form>

        {error && (
          <div className="text-red-500 text-center mb-8">
            {error}
          </div>
        )}

        {profile && <ProfileCard profile={profile} />}
      </main>
    </div>
  );
};

export default Home; 