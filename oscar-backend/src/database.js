const path = require('path');
const sqlite3 = require('sqlite3').verbose();

const DB_PATH = path.join(__dirname, '..', 'oscar.db');
const db = new sqlite3.Database(DB_PATH);

function run(sql, params = []) {
  return new Promise((resolve, reject) => {
    db.run(sql, params, function (err) {
      if (err) reject(err);
      else resolve(this);
    });
  });
}

function get(sql, params = []) {
  return new Promise((resolve, reject) => {
    db.get(sql, params, (err, row) => {
      if (err) reject(err);
      else resolve(row);
    });
  });
}

function all(sql, params = []) {
  return new Promise((resolve, reject) => {
    db.all(sql, params, (err, rows) => {
      if (err) reject(err);
      else resolve(rows);
    });
  });
}

async function inicializarBanco() {
  await run('PRAGMA foreign_keys = ON');

  await run(`
    CREATE TABLE IF NOT EXISTS usuarios (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      login TEXT NOT NULL UNIQUE,
      senha TEXT NOT NULL,
      token INTEGER UNIQUE
    )
  `);

  await run('CREATE INDEX IF NOT EXISTS idx_usuarios_login ON usuarios(login)');

  await run(`
    CREATE TABLE IF NOT EXISTS votos (
      id INTEGER PRIMARY KEY AUTOINCREMENT,
      usuario_id INTEGER NOT NULL UNIQUE,
      filme_id TEXT NOT NULL,
      filme_nome TEXT NOT NULL,
      diretor_id TEXT NOT NULL,
      diretor_nome TEXT NOT NULL,
      data_voto TEXT NOT NULL,
      FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
    )
  `);

  const usuariosIniciais = [
    { login: 'ana.silva', senha: '123' },      // nunca usado, sem voto
    { login: 'bruno.lima', senha: '123' },     // nunca usado, sem voto
    { login: 'carla.souza', senha: '123' },    // já votou (seed abaixo)
    { login: 'diego.costa', senha: '123' },    // livre para teste
    { login: 'elena.rocha', senha: '123' }     // livre para teste
  ];

  for (const u of usuariosIniciais) {
    await run(
      'INSERT OR IGNORE INTO usuarios (login, senha, token) VALUES (?, ?, NULL)',
      [u.login, u.senha]
    );
  }

  // Garante que o usuário carla.souza tenha um voto já confirmado no banco
  const carla = await get('SELECT id FROM usuarios WHERE login = ?', ['carla.souza']);
  if (carla) {
    const votoExistente = await get('SELECT id FROM votos WHERE usuario_id = ?', [carla.id]);
    if (!votoExistente) {
      await run(
        `INSERT INTO votos (usuario_id, filme_id, filme_nome, diretor_id, diretor_nome, data_voto)
         VALUES (?, ?, ?, ?, ?, ?)`,
        [
          carla.id,
          '10',
          'La La Land',
          '1',
          'James Cameron',
          new Date().toISOString()
        ]
      );
    }
  }
}

module.exports = {
  db,
  run,
  get,
  all,
  inicializarBanco
};
