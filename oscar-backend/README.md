# Oscar Backend (Sistema Central)

API RESTful em Node.js + Express + SQLite para autenticação, geração de token de votação e registro de votos do **Oscar App**.

## Como rodar localmente

```bash
npm install
npm start
```

O servidor sobe por padrão na porta `3000` (`http://localhost:3000`).  
No emulador Android, utilize `http://10.0.2.2:3000/`.

Ao iniciar, o arquivo `oscar.db` é criado automaticamente com as tabelas `usuarios` e `votos` e os 5 usuários de teste abaixo.

## Usuários de Teste Pré-Cadastrados

| Login | Senha | Situação Inicial |
| :--- | :--- | :--- |
| `ana.silva` | `123` | Nunca usado / sem voto |
| `bruno.lima` | `123` | Nunca usado / sem voto |
| `carla.souza` | `123` | Já possui voto confirmado no banco |
| `diego.costa` | `123` | Livre para teste / sem voto |
| `elena.rocha` | `123` | Livre para teste / sem voto |

## Endpoints

### `POST /login`
Recebe `{ "login": "...", "senha": "..." }`.
- `200`: `{ "sucesso": true, "usuarioId": 1, "login": "...", "token": 42, "jaVotou": false, "filmeVotado": null, "diretorVotado": null }`
- `400`: Campos obrigatórios vazios
- `401`: Credenciais inválidas

### `POST /votar`
Recebe `{ "usuarioId": 1, "token": 42, "filmeId": "1", "filmeNome": "...", "diretorId": "15", "diretorNome": "..." }`.
- `200`: `{ "sucesso": true, "mensagem": "Voto registrado com sucesso!" }`
- `400`: Campos obrigatórios ausentes
- `401`: Token inválido para o usuário
- `409`: Usuário já votou (voto duplicado rejeitado)
