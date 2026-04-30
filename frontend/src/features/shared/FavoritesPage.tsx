import { useEffect, useState } from "react";
import { api } from "./api";

type Favorite = { id: number; targetType: string; targetId: number };

export function FavoritesPage() {
  const [favorites, setFavorites] = useState<Favorite[]>([]);
  useEffect(() => {
    api<Favorite[]>("/favorites").then(setFavorites);
  }, []);
  return (
    <div>
      <h2>Favorites</h2>
      <ul>
        {favorites.map((favorite) => (
          <li key={favorite.id}>
            {favorite.targetType} #{favorite.targetId}
          </li>
        ))}
      </ul>
    </div>
  );
}
