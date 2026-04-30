import { FormEvent, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "./api";

type Brand = { id: number; name: string; description?: string };

export function HomePage() {
  const [brands, setBrands] = useState<Brand[]>([]);
  const [name, setName] = useState("");
  const [description, setDescription] = useState("");

  const load = async () => setBrands(await api<Brand[]>("/brands"));
  useEffect(() => {
    load();
  }, []);

  async function submit(e: FormEvent) {
    e.preventDefault();
    await api<Brand>("/brands", { method: "POST", body: JSON.stringify({ name, description }) });
    setName("");
    setDescription("");
    await load();
  }

  return (
    <div>
      <h2>Brands</h2>
      <form onSubmit={submit} style={{ display: "flex", gap: 8 }}>
        <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Brand name" required />
        <input value={description} onChange={(e) => setDescription(e.target.value)} placeholder="Description" />
        <button type="submit">Create</button>
      </form>
      <ul>
        {brands.map((brand) => (
          <li key={brand.id}>
            <Link to={`/brands/${brand.id}`}>{brand.name}</Link>
          </li>
        ))}
      </ul>
    </div>
  );
}
