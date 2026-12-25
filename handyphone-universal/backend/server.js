import { WebSocketServer } from "ws";
import { randomBytes, scryptSync, timingSafeEqual } from "node:crypto";

const PORT = Number(process.env.PORT || 8787);
const wss = new WebSocketServer({ port: PORT, maxPayload: 16 * 1024 });
const users = new Map();       // demo in-memory accounts; resets on restart
const online = new Map();

function send(ws, obj) {
  if (ws.readyState === ws.OPEN) ws.send(JSON.stringify(obj));
}
function safeName(value) {
  return typeof value === "string" && /^[A-Za-z0-9_]{3,16}$/.test(value);
}
function hashPassword(password, salt) {
  return scryptSync(password, salt, 64);
}

wss.on("connection", (ws) => {
  let current = null;
  ws.on("message", (raw) => {
    let packet;
    try { packet = JSON.parse(raw.toString()); } catch { return send(ws, {type:"error", text:"Invalid JSON."}); }
    if (packet.type === "auth") {
      const { username, password } = packet;
      if (!safeName(username) || typeof password !== "string" || password.length < 8 || password.length > 128)
        return send(ws, {type:"error", text:"Use a 3–16 character username and password of at least 8 characters."});
      let account = users.get(username.toLowerCase());
      if (!account) {
        const salt = randomBytes(16);
        account = { username, salt, hash: hashPassword(password, salt) };
        users.set(username.toLowerCase(), account);
      } else {
        const candidate = hashPassword(password, account.salt);
        if (!timingSafeEqual(candidate, account.hash))
          return send(ws, {type:"error", text:"Incorrect password."});
      }
      if (online.has(username.toLowerCase())) {
        const old = online.get(username.toLowerCase());
        send(old, {type:"error", text:"Your account signed in elsewhere."});
        old.close();
      }
      current = username;
      online.set(username.toLowerCase(), ws);
      send(ws, {type:"status", text:`Signed in as ${username}.`});
      return;
    }
    if (!current) return send(ws, {type:"error", text:"Sign in first."});
    if (packet.type === "message") {
      const to = typeof packet.to === "string" ? packet.to.toLowerCase() : "";
      const body = typeof packet.body === "string" ? packet.body.trim() : "";
      if (!safeName(packet.to) || !body || body.length > 2000)
        return send(ws, {type:"error", text:"Invalid recipient or message (max 2000 characters)."});
      const recipient = online.get(to);
      if (!recipient) return send(ws, {type:"error", text:"Recipient is offline or not registered on this service."});
      send(recipient, {type:"message", from:current, body});
      send(ws, {type:"status", text:`Delivered to ${packet.to}.`});
      return;
    }
    send(ws, {type:"error", text:"Unsupported operation in this prototype."});
  });
  ws.on("close", () => {
    if (current && online.get(current.toLowerCase()) === ws) online.delete(current.toLowerCase());
  });
});

console.log(`Universal Phone backend listening on ws://localhost:${PORT}`);
