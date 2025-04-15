import React from 'react';

interface ProfileData {
  _id: string;
  name: string;
  [key: string]: any;
}

interface ProfileCardProps {
  profile: ProfileData;
}

const ProfileCard: React.FC<ProfileCardProps> = ({ profile }) => {
  // Remove _id e name do objeto para mostrar separadamente
  const { _id, name, ...restData } = profile;

  return (
    <div className="bg-minecraft-dark border-2 border-minecraft-green p-6 rounded-lg text-white">
      <div className="mb-6">
        <h2 className="text-2xl font-minecraft text-minecraft-green mb-2">
          Nome: {name}
        </h2>
        <p className="text-minecraft-gray">
          ID: {_id}
        </p>
      </div>

      <div className="bg-minecraft-gray p-4 rounded">
        <pre className="text-sm overflow-x-auto">
          {JSON.stringify(restData, null, 2)}
        </pre>
      </div>
    </div>
  );
};

export default ProfileCard; 