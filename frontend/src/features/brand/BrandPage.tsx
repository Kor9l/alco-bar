import { FormEvent, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { CommentsSection } from "../comments/CommentsSection";
import { api, shareLink } from "../shared/api";

type Product = { id: number; name: string };
type AlcoholType =
  | "VODKA" | "BEER" | "WINE" | "WHISKY" | "RUM" | "GIN" | "TEQUILA"
  | "COGNAC" | "BRANDY" | "LIQUEUR" | "CIDER" | "SAKE" | "MEAD" | "CHAMPAGNE" | "COCKTAIL" | "OTHER";

const alcoholTypes: AlcoholType[] = [
  "VODKA", "BEER", "WINE", "WHISKY", "RUM", "GIN", "TEQUILA",
  "COGNAC", "BRANDY", "LIQUEUR", "CIDER", "SAKE", "MEAD", "CHAMPAGNE", "COCKTAIL", "OTHER"
];

export function BrandPage() {
  const { brandId } = useParams();
  const id = Number(brandId);
  const [products, setProducts] = useState<Product[]>([]);
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");
  const [alcoholType, setAlcoholType] = useState<AlcoholType>("VODKA");
  const [composition, setComposition] = useState("");
  const [alcoholByVolume, setAlcoholByVolume] = useState("");
  const [bitternessIbu, setBitternessIbu] = useState("");
  const [sugarGPerL, setSugarGPerL] = useState("");
  const [agingMonths, setAgingMonths] = useState("");
  const [servingTemperature, setServingTemperature] = useState("");
  const [countryOfOrigin, setCountryOfOrigin] = useState("");

  const load = async () => setProducts(await api<Product[]>(`/brands/${id}/products`));
  useEffect(() => {
    if (!Number.isNaN(id)) {
      load();
    }
  }, [id]);

  async function createProduct(e: FormEvent) {
    e.preventDefault();
    await api(`/brands/${id}/products`, {
      method: "POST",
      body: JSON.stringify({
        name,
        description,
        alcoholType,
        composition,
        alcoholByVolume: alcoholByVolume ? Number(alcoholByVolume) : null,
        bitternessIbu: bitternessIbu ? Number(bitternessIbu) : null,
        sugarGPerL: sugarGPerL ? Number(sugarGPerL) : null,
        agingMonths: agingMonths ? Number(agingMonths) : null,
        servingTemperature,
        countryOfOrigin
      })
    });
    setName("");
    setDescription("");
    await load();
  }

  async function rate(value: number) {
    await api("/ratings", { method: "POST", body: JSON.stringify({ targetType: "BRAND", targetId: id, value }) });
  }

  async function subscribe() {
    await api("/subscriptions", { method: "POST", body: JSON.stringify({ targetType: "BRAND", targetId: id }) });
  }

  async function favorite() {
    await api("/favorites", { method: "POST", body: JSON.stringify({ targetType: "BRAND", targetId: id }) });
  }

  return (
    <div>
      <h2>Brand #{id}</h2>
      <button onClick={() => rate(5)}>Rate 5</button>
      <button onClick={favorite}>Favorite</button>
      <button onClick={subscribe}>Notify</button>
      <button onClick={() => shareLink(`/brands/${id}`)}>Share brand</button>
      <h3>Create Product</h3>
      <form onSubmit={createProduct}>
        <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Product name" required />
        <input value={description} onChange={(e) => setDescription(e.target.value)} placeholder="Description" />
        <select value={alcoholType} onChange={(e) => setAlcoholType(e.target.value as AlcoholType)}>
          {alcoholTypes.map((type) => (
            <option key={type} value={type}>{type}</option>
          ))}
        </select>
        <input value={composition} onChange={(e) => setComposition(e.target.value)} placeholder="Composition" />
        <input value={alcoholByVolume} onChange={(e) => setAlcoholByVolume(e.target.value)} placeholder="ABV %" />
        <input value={bitternessIbu} onChange={(e) => setBitternessIbu(e.target.value)} placeholder="IBU" />
        <input value={sugarGPerL} onChange={(e) => setSugarGPerL(e.target.value)} placeholder="Sugar g/L" />
        <input value={agingMonths} onChange={(e) => setAgingMonths(e.target.value)} placeholder="Aging months" />
        <input value={servingTemperature} onChange={(e) => setServingTemperature(e.target.value)} placeholder="Serving temperature" />
        <input value={countryOfOrigin} onChange={(e) => setCountryOfOrigin(e.target.value)} placeholder="Country of origin" />
        <button type="submit">Create product</button>
      </form>
      <ul>
        {products.map((product) => (
          <li key={product.id}>
            <Link to={`/products/${product.id}`}>{product.name}</Link>
          </li>
        ))}
      </ul>
      <CommentsSection brandId={id} />
    </div>
  );
}
