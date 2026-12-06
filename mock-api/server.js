// Serveur de test (aucune dépendance) : node server.js  ->  http://localhost:3000/api
// Depuis l'émulateur Android, l'adresse est http://10.0.2.2:3000/api/ (déjà dans Constants.java)
const http = require("http");
const BASE = { lat: 37.4220, lng: -122.0840 };   // position par défaut de l'émulateur Android
const dishes = [
  { id: 1, cookId: 1, cookName: "Amina", name: "Couscous au poulet", description: "Semoule roulée à la main, poulet fermier et légumes de saison.", price: 14.5, category: "PLAT", rating: 4.7, dLat: 0.008, dLng: 0.005 },
  { id: 2, cookId: 2, cookName: "Sami", name: "Brik à l'œuf", description: "Feuille croustillante, œuf coulant, thon et persil.", price: 4.0, category: "ENTREE", rating: 4.5, dLat: 0.012, dLng: -0.006 },
  { id: 3, cookId: 3, cookName: "Karim", name: "Gratin de légumes", description: "Légumes du marché, béchamel maison.", price: 9.0, category: "PLAT", rating: 4.4, dLat: -0.015, dLng: 0.01 },
  { id: 4, cookId: 4, cookName: "Lina", name: "Gâteau à la cerise", description: "Gâteau moelleux, cerises et crème.", price: 6.5, category: "DESSERT", rating: 4.8, dLat: 0.02, dLng: 0.015 },
  { id: 5, cookId: 3, cookName: "Karim", name: "Salade fraîcheur", description: "Salade de saison, tomates, olives.", price: 7.0, category: "ENTREE", rating: 4.3, dLat: -0.03, dLng: -0.02 },
  { id: 6, cookId: 1, cookName: "Amina", name: "Tajine d'agneau", description: "Agneau mijoté, pruneaux et amandes.", price: 16.0, category: "PLAT", rating: 4.9, dLat: 0.06, dLng: 0.05 },
].map(d => ({ ...d, photoUrl: "", latitude: BASE.lat + d.dLat, longitude: BASE.lng + d.dLng, distanceKm: 0 }));
const orders = new Map();   // clientUuid -> commande (évite les doublons)
let nextId = 100, nextOrder = 1000, nextUser = 10;
const users = new Map();   // e-mail -> compte

const km = (a, b, c, d) => {
  const r = x => x * Math.PI / 180, R = 6371;
  const h = Math.sin(r(c - a) / 2) ** 2 + Math.cos(r(a)) * Math.cos(r(c)) * Math.sin(r(d - b) / 2) ** 2;
  return R * 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
};
const send = (res, code, body) => { res.writeHead(code, { "Content-Type": "application/json" }); res.end(JSON.stringify(body)); };
const page = items => ({ page: 0, total: items.length, items });

http.createServer((req, res) => {
  const url = new URL(req.url, "http://localhost");
  const path = url.pathname.replace(/^\/api/, "");
  let raw = "";
  req.on("data", c => raw += c);
  req.on("end", () => {
    const body = raw && req.headers["content-type"]?.includes("json") ? JSON.parse(raw) : {};
    console.log(req.method, req.url);
    if (req.method === "POST" && path === "/auth/register") {
      const email = String(body.email || "").trim().toLowerCase();
      if (!email || !body.password || !body.name) return send(res, 400, { error: "champs manquants" });
      if (users.has(email)) return send(res, 409, { error: "e-mail déjà utilisé" });
      const user = { id: nextUser++, name: body.name, email, password: body.password, role: body.role === "COOK" ? "COOK" : "CLIENT" };
      users.set(email, user);
      return send(res, 201, { token: "token-" + user.id, userId: user.id, role: user.role, name: user.name });
    }
    if (req.method === "POST" && path === "/auth/login") {
      const user = users.get(String(body.email || "").trim().toLowerCase());
      if (user) {   // compte créé via l'inscription : le mot de passe est vérifié
        if (user.password !== body.password) return send(res, 401, { error: "identifiants incorrects" });
        return send(res, 200, { token: "token-" + user.id, userId: user.id, role: user.role, name: user.name });
      }
      // sinon : compte de démonstration (n'importe quel e-mail / mot de passe)
      return send(res, 200, { token: "demo-token", userId: 1, role: "COOK", name: "Démo" });
    }
    if (req.method === "GET" && path === "/dishes") {
      const cat = url.searchParams.get("category");
      return send(res, 200, page(dishes.filter(d => !cat || d.category === cat)));
    }
    if (req.method === "GET" && path === "/dishes/nearby") {
      const lat = +url.searchParams.get("lat"), lng = +url.searchParams.get("lng"), radius = +url.searchParams.get("radius") || 5;
      const items = dishes.map(d => ({ ...d, distanceKm: +km(lat, lng, d.latitude, d.longitude).toFixed(1) }))
        .filter(d => d.distanceKm <= radius).sort((a, b) => a.distanceKm - b.distanceKm);
      return send(res, 200, page(items));
    }
    const one = path.match(/^\/dishes\/(\d+)$/);
    if (req.method === "GET" && one) { const d = dishes.find(x => x.id === +one[1]); return d ? send(res, 200, d) : send(res, 404, {}); }
    if (req.method === "POST" && path === "/dishes") { const d = { ...body, id: nextId++ }; dishes.push(d); return send(res, 201, d); }
    if (req.method === "POST" && /^\/dishes\/\d+\/photo$/.test(path)) return send(res, 200, {});
    if (req.method === "POST" && path === "/orders") {
      if (!orders.has(body.clientUuid)) orders.set(body.clientUuid, { id: nextOrder++, clientUuid: body.clientUuid, status: "ACCEPTED", total: body.total });
      return send(res, 201, orders.get(body.clientUuid));
    }
    send(res, 404, { error: "not found" });
  });
}).listen(3000, () => console.log("Mock API sur http://localhost:3000/api"));
