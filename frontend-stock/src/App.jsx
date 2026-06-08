import { useEffect, useState } from "react";
import "./App.css";

const API_BASE_URL = "http://localhost:8088/api/stock";

function App() {
  const [products, setProducts] = useState([]);
  const [form, setForm] = useState({
    name: "",
    description: "",
    barcode: "",
    price: "",
    minimumStock: "",
  });

  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState("");

  useEffect(() => {
    loadProducts();
  }, []);

  const loadProducts = async () => {
    try {
      setLoading(true);

      const response = await fetch(`${API_BASE_URL}/products`);

      if (!response.ok) {
        throw new Error("Error al obtener productos");
      }

      const data = await response.json();
      setProducts(data);
    } catch (error) {
      setMessage(error.message);
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (event) => {
    const { name, value } = event.target;

    setForm({
      ...form,
      [name]: value,
    });
  };

  const createProduct = async (event) => {
    event.preventDefault();

    try {
      const newProduct = {
        name: form.name,
        description: form.description,
        barcode: form.barcode,
        price: Number(form.price),
        minimumStock: Number(form.minimumStock),
      };

      const response = await fetch(`${API_BASE_URL}/products`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(newProduct),
      });

      if (!response.ok) {
        throw new Error("Error al crear producto");
      }

      setMessage("Producto creado correctamente");

      setForm({
        name: "",
        description: "",
        barcode: "",
        price: "",
        minimumStock: "",
      });

      loadProducts();
    } catch (error) {
      setMessage(error.message);
    }
  };

  return (
    <div className="app-container">
      <h1>Sistema de Stock</h1>
      <p className="subtitle">Almacén - Gestión básica de productos</p>

      <section className="card">
        <h2>Crear producto</h2>

        <form onSubmit={createProduct} className="product-form">
          <input
            type="text"
            name="name"
            placeholder="Nombre del producto"
            value={form.name}
            onChange={handleChange}
            required
          />

          <input
            type="text"
            name="description"
            placeholder="Descripción"
            value={form.description}
            onChange={handleChange}
          />

          <input
            type="text"
            name="barcode"
            placeholder="Código de barras"
            value={form.barcode}
            onChange={handleChange}
          />

          <input
            type="number"
            name="price"
            placeholder="Precio"
            value={form.price}
            onChange={handleChange}
            required
          />

          <input
            type="number"
            name="minimumStock"
            placeholder="Stock mínimo"
            value={form.minimumStock}
            onChange={handleChange}
            required
          />

          <button type="submit">Guardar producto</button>
        </form>

        {message && <p className="message">{message}</p>}
      </section>

      <section className="card">
        <div className="section-header">
          <h2>Productos</h2>
          <button onClick={loadProducts}>Actualizar</button>
        </div>

        {loading ? (
          <p>Cargando productos...</p>
        ) : (
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Nombre</th>
                <th>Código</th>
                <th>Precio</th>
                <th>Stock actual</th>
                <th>Stock mínimo</th>
                <th>Activo</th>
              </tr>
            </thead>

            <tbody>
              {products.map((product) => (
                <tr key={product.id}>
                  <td>{product.id}</td>
                  <td>{product.name}</td>
                  <td>{product.barcode}</td>
                  <td>${product.price}</td>
                  <td>{product.currentStock}</td>
                  <td>{product.minimumStock}</td>
                  <td>{product.active ? "Sí" : "No"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  );
}

export default App;