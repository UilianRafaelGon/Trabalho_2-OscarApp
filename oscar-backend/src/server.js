const express = require('express');
const { inicializarBanco, get, run } = require('./database');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());

/**
 * Gera um token inteiro aleatório entre 0 e 100 que não esteja em uso por outro usuário.
 */
async function gerarTokenUnico(usuarioId) {
  for (let tentativa = 0; tentativa < 200; tentativa++) {
    const token = Math.floor(Math.random() * 101);
    const emUso = await get(
      'SELECT id FROM usuarios WHERE token = ? AND id != ?',
      [token, usuarioId]
    );
    if (!emUso) {
      return token;
    }
  }
  throw new Error('Não foi possível gerar um token único.');
}

app.get('/', (req, res) => {
  res.status(200).json({
    sucesso: true,
    mensagem: 'Oscar App - Sistema Central ativo.'
  });
});

/**
 * POST /login
 * Valida login e senha, gera token (0..100) vinculado ao usuário e retorna status do voto.
 */
app.post('/login', async (req, res) => {
  try {
    const { login, senha } = req.body || {};

    if (!login || !senha || String(login).trim() === '' || String(senha).trim() === '') {
      return res.status(400).json({
        sucesso: false,
        mensagem: 'Login e senha são obrigatórios.'
      });
    }

    const usuario = await get(
      'SELECT id, login, senha FROM usuarios WHERE login = ?',
      [String(login).trim()]
    );

    if (!usuario || usuario.senha !== String(senha)) {
      return res.status(401).json({
        sucesso: false,
        mensagem: 'Login ou senha inválidos.'
      });
    }

    const token = await gerarTokenUnico(usuario.id);
    await run('UPDATE usuarios SET token = ? WHERE id = ?', [token, usuario.id]);

    const voto = await get(
      'SELECT filme_id, filme_nome, diretor_id, diretor_nome FROM votos WHERE usuario_id = ?',
      [usuario.id]
    );

    return res.status(200).json({
      sucesso: true,
      usuarioId: usuario.id,
      login: usuario.login,
      token,
      jaVotou: Boolean(voto),
      filmeId: voto ? voto.filme_id : null,
      filmeVotado: voto ? voto.filme_nome : null,
      diretorId: voto ? voto.diretor_id : null,
      diretorVotado: voto ? voto.diretor_nome : null
    });
  } catch (err) {
    console.error('Erro em POST /login:', err);
    return res.status(500).json({
      sucesso: false,
      mensagem: 'Erro interno no servidor.'
    });
  }
});

/**
 * POST /votar
 * Valida token do usuário, impede voto duplicado e persiste o voto no SQLite.
 */
app.post('/votar', async (req, res) => {
  try {
    const { usuarioId, token, filmeId, filmeNome, diretorId, diretorNome } = req.body || {};

    const tokenNumero = Number(token);
    if (
      usuarioId === undefined || usuarioId === null || String(usuarioId).trim() === '' ||
      token === undefined || token === null || String(token).trim() === '' ||
      !Number.isInteger(tokenNumero) || tokenNumero < 0 || tokenNumero > 100 ||
      !filmeId || !filmeNome || !diretorId || !diretorNome
    ) {
      return res.status(400).json({
        sucesso: false,
        mensagem: 'Todos os campos do voto e um token válido (0 a 100) são obrigatórios.'
      });
    }

    const usuario = await get(
      'SELECT id, token FROM usuarios WHERE id = ?',
      [Number(usuarioId)]
    );

    if (!usuario || usuario.token === null || Number(usuario.token) !== tokenNumero) {
      return res.status(401).json({
        sucesso: false,
        mensagem: 'Token inválido para este usuário.'
      });
    }

    const votoExistente = await get(
      'SELECT id FROM votos WHERE usuario_id = ?',
      [usuario.id]
    );

    if (votoExistente) {
      return res.status(409).json({
        sucesso: false,
        mensagem: 'Este usuário já confirmou seu voto e não pode votar novamente.'
      });
    }

    await run(
      `INSERT INTO votos (usuario_id, filme_id, filme_nome, diretor_id, diretor_nome, data_voto)
       VALUES (?, ?, ?, ?, ?, ?)`,
      [
        usuario.id,
        String(filmeId),
        String(filmeNome),
        String(diretorId),
        String(diretorNome),
        new Date().toISOString()
      ]
    );

    return res.status(200).json({
      sucesso: true,
      mensagem: 'Voto registrado com sucesso!'
    });
  } catch (err) {
    if (err && err.code === 'SQLITE_CONSTRAINT') {
      return res.status(409).json({
        sucesso: false,
        mensagem: 'Este usuário já confirmou seu voto.'
      });
    }
    console.error('Erro em POST /votar:', err);
    return res.status(500).json({
      sucesso: false,
      mensagem: 'Erro interno no servidor.'
    });
  }
});

inicializarBanco()
  .then(() => {
    app.listen(PORT, () => {
      console.log(`Sistema Central rodando em http://localhost:${PORT}`);
    });
  })
  .catch((err) => {
    console.error('Falha ao inicializar o banco de dados:', err);
    process.exit(1);
  });
