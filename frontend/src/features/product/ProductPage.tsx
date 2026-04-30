import { useParams } from "react-router-dom";
import { CommentsSection } from "../comments/CommentsSection";
import { api, shareLink } from "../shared/api";
import { useEffect, useState } from "react";

type ProductDetails = {
  id: number;
  name: string;
  description?: string;
  alcoholType?: string;
  composition?: string;
  alcoholByVolume?: number;
  bitternessIbu?: number;
  sugarGPerL?: number;
  agingMonths?: number;
  servingTemperature?: string;
  countryOfOrigin?: string;
};

export function ProductPage() {
  const { productId } = useParams();
  const id = Number(productId);
  const [product, setProduct] = useState<ProductDetails | null>(null);

  useEffect(() => {
    if (!Number.isNaN(id)) {
      api<ProductDetails>(`/products/${id}`).then(setProduct);
    }
  }, [id]);

  async function rate(value: number) {
    await api("/ratings", { method: "POST", body: JSON.stringify({ targetType: "PRODUCT", targetId: id, value }) });
  }

  async function favorite() {
    await api("/favorites", { method: "POST", body: JSON.stringify({ targetType: "PRODUCT", targetId: id }) });
  }

  async function subscribe() {
    await api("/subscriptions", { method: "POST", body: JSON.stringify({ targetType: "PRODUCT", targetId: id }) });
  }

  async function addPhoto() {
    await api("/photos", {
      method: "POST",
      body: JSON.stringify({ targetType: "PRODUCT", targetId: id, url: "https://picsum.photos/300" })
    });
  }

  return (
    <div>
      <h2>Product #{id}</h2>
      {product && (
        <div>
          <div><strong>Name:</strong> {product.name}</div>
          <div><strong>Type:</strong> {product.alcoholType ?? "N/A"}</div>
          <div><strong>Composition:</strong> {product.composition ?? "N/A"}</div>
          <div><strong>ABV:</strong> {product.alcoholByVolume ?? "N/A"}</div>
          <div><strong>IBU:</strong> {product.bitternessIbu ?? "N/A"}</div>
          <div><strong>Sugar g/L:</strong> {product.sugarGPerL ?? "N/A"}</div>
          <div><strong>Aging (months):</strong> {product.agingMonths ?? "N/A"}</div>
          <div><strong>Serving temp:</strong> {product.servingTemperature ?? "N/A"}</div>
          <div><strong>Country:</strong> {product.countryOfOrigin ?? "N/A"}</div>
        </div>
      )}
      <button onClick={() => rate(5)}>Rate 5</button>
      <button onClick={favorite}>Favorite</button>
      <button onClick={subscribe}>Notify</button>
      <button onClick={addPhoto}>Add photo</button>
      <button onClick={() => shareLink(`/products/${id}`)}>Share product</button>
      <CommentsSection productId={id} />
    </div>
  );
}
