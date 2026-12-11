import { createServer } from 'node:http';
import { createHmac, randomBytes, randomInt, timingSafeEqual } from 'node:crypto';
import { initializeApp, applicationDefault } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import nodemailer from 'nodemailer';

const { GMAIL_USER, GMAIL_APP_PASSWORD, GOOGLE_APPLICATION_CREDENTIALS } = process.env;
if (!GMAIL_USER || !GMAIL_APP_PASSWORD || !GOOGLE_APPLICATION_CREDENTIALS) {
  throw new Error('Configura GMAIL_USER, GMAIL_APP_PASSWORD y GOOGLE_APPLICATION_CREDENTIALS.');
}
initializeApp({ credential: applicationDefault() });
const auth = getAuth();
const mail = nodemailer.createTransport({
  service: 'gmail',
  auth: { user: GMAIL_USER, pass: GMAIL_APP_PASSWORD.replaceAll(' ', '') },
  connectionTimeout: 10_000,
  socketTimeout: 15_000,
});
const secreto = randomBytes(32);
const solicitudes = new Map();
const duracion = 10 * 60_000;
const enfriamiento = 60_000;
let ventana = Date.now();
let envios = 0;

function firma(correo, valor) {
  return createHmac('sha256', secreto).update(correo + ':' + valor).digest();
}

function responder(res, status, datos = {}) {
  res.writeHead(status, { 'Content-Type': 'application/json', 'Cache-Control': 'no-store' });
  res.end(JSON.stringify(datos));
}

class SolicitudInvalida extends Error {}

async function leer(req) {
  let contenido = '';
  for await (const bloque of req) {
    contenido += bloque;
    if (contenido.length > 4096) throw new SolicitudInvalida();
  }
  try {
    const datos = JSON.parse(contenido);
    if (!datos || typeof datos !== 'object' || Array.isArray(datos)) throw new SolicitudInvalida();
    return datos;
  } catch {
    throw new SolicitudInvalida();
  }
}

const server = createServer(async (req, res) => {
  if (req.method !== 'POST' || req.headers.origin || !['127.0.0.1:8787', '10.0.2.2:8787'].includes(req.headers.host) ||
      req.headers['content-type']?.split(';')[0] !== 'application/json') return responder(res, 403);

  try {
    const datos = await leer(req);
    const correo = typeof datos.correo === 'string' ? datos.correo.trim().toLowerCase() : '';
    if (correo.length > 254 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo)) return responder(res, 400);
    const ahora = Date.now();
    let solicitud = solicitudes.get(correo);

    if (req.url === '/solicitar') {
      if (ahora - ventana >= duracion) {
        ventana = ahora;
        envios = 0;
      }
      if (solicitud && ahora - solicitud.creado < enfriamiento) return responder(res, 429);
      if (envios >= 30) return responder(res, 429);
      envios++;
      for (const [email, entrada] of solicitudes) {
        if (entrada.vence <= ahora) solicitudes.delete(email);
      }

      const codigo = String(randomInt(0, 1_000_000)).padStart(6, '0');
      solicitud = { creado: ahora, vence: ahora + duracion, intentos: 0, firma: firma(correo, codigo) };
      solicitudes.set(correo, solicitud);
      try {
        const usuario = await auth.getUserByEmail(correo);
        if (!usuario.disabled && usuario.providerData.some(proveedor => proveedor.providerId === 'password')) {
          await mail.sendMail({
            from: { name: 'MediCerca', address: GMAIL_USER },
            to: { address: correo, name: '' },
            subject: 'Tu código de recuperación de MediCerca',
            text: 'Tu código de recuperación es ' + codigo + '. Vence en 10 minutos y solo se puede usar una vez. Si no lo solicitaste, ignora este correo.',
          });
          solicitud.uid = usuario.uid;
        }
      } catch (error) {
        if (error.code !== 'auth/user-not-found') {
          if (solicitudes.get(correo) === solicitud) solicitudes.delete(correo);
          throw error;
        }
      }
      return responder(res, 200);
    }

    if (!solicitud?.uid || solicitud.vence <= ahora) return responder(res, 400);

    if (req.url === '/verificar') {
      if (solicitud.token || solicitud.intentos >= 5) return responder(res, 400);
      solicitud.intentos++;
      if (typeof datos.codigo !== 'string' || !/^[0-9]{6}$/.test(datos.codigo) ||
          !timingSafeEqual(solicitud.firma, firma(correo, datos.codigo))) return responder(res, 400);
      const token = randomBytes(32).toString('hex');
      solicitud.token = firma(correo, token);
      return responder(res, 200, { token });
    }

    if (req.url === '/actualizar') {
      const { token, clave } = datos;
      if (!solicitud.token || typeof token !== 'string' || !/^[a-f0-9]{64}$/.test(token) ||
          !timingSafeEqual(solicitud.token, firma(correo, token))) return responder(res, 400);
      if (typeof clave !== 'string' || clave.length < 8 || clave.length > 128 ||
          !/\p{L}/u.test(clave) || !/\p{Nd}/u.test(clave)) return responder(res, 400);
      delete solicitud.token;
      solicitud.intentos = 5;
      try {
        const usuario = await auth.getUser(solicitud.uid);
        if (usuario.disabled || usuario.email?.toLowerCase() !== correo) return responder(res, 400);
        await auth.updateUser(usuario.uid, { password: clave });
      } catch (error) {
        if (error.code === 'auth/user-not-found') return responder(res, 400);
        throw error;
      }
      return responder(res, 200);
    }

    return responder(res, 404);
  } catch (error) {
    if (error instanceof SolicitudInvalida) return responder(res, 400);
    console.error('Falló la recuperación local:', error.code ?? error.name);
    return responder(res, 500);
  }
});

server.listen(8787, '127.0.0.1', () => console.log('Recuperación local en http://127.0.0.1:8787'));
