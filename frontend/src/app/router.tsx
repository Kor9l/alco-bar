import { Route, Routes } from "react-router-dom";
import { BrandPage } from "../features/brand/BrandPage";
import { ProductPage } from "../features/product/ProductPage";
import { FavoritesPage } from "../features/shared/FavoritesPage";
import { HomePage } from "../features/shared/HomePage";
import { ProfilePage } from "../features/shared/ProfilePage";

export function AppRouter() {
  return (
    <Routes>
      <Route path="/" element={<HomePage />} />
      <Route path="/brands/:brandId" element={<BrandPage />} />
      <Route path="/products/:productId" element={<ProductPage />} />
      <Route path="/favorites" element={<FavoritesPage />} />
      <Route path="/profile" element={<ProfilePage />} />
    </Routes>
  );
}
