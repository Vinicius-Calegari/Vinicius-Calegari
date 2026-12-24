<p><picture>
  <source media="(max-width: 600px) and (prefers-color-scheme: dark)" srcset="assets/cena-escuro-celular.svg">
  <source media="(max-width: 600px)" srcset="assets/cena-claro-celular.svg">
  <source media="(prefers-color-scheme: dark)" srcset="assets/cena-escuro.svg">
  <img src="assets/cena-claro.svg" width="100%" alt="Vinícius Calegari. Animação: o carrinho RC com ESP32 chega, o sensor avisa o Arduino e a cancela SmartGate abre para ele passar.">
</picture></p>

Estudante de **Engenharia de Controle e Automação na UFLA** e Técnico em Informática.  
Escrevo firmware para **ESP32 e Arduino** e interfaces em **React e React Native**.

Procuro estágio ou vaga júnior em automação, controle de processos ou desenvolvimento, remoto ou presencial em Lavras/MG.

[Portfólio](https://viniciuscalegari.netlify.app) · [LinkedIn](https://www.linkedin.com/in/vinicius-calegari-dev) · [E-mail](mailto:viniciusandradecalegari@gmail.com)

---

### Hardware e automação

**[carrinho-rc](https://github.com/Vinicius-Calegari/carrinho-rc)** · ESP32, C++, React Native  
Carrinho RC com firmware em Bluetooth Clássico e BLE ao mesmo tempo, controle pelo navegador (Web Bluetooth) e por app Android. Ponte H L298N com 4 motores DC, tração diferencial e parada de emergência.  
[Controle web](https://vinicius-calegari.github.io/carrinho-rc/)

**[SmartGate-Arduino](https://github.com/Vinicius-Calegari/SmartGate-Arduino)** · Arduino, C++  
Cancela automática bidirecional: dois sensores ultrassônicos e uma máquina de estados identificam o sentido de passagem. O servo abre e fecha aos poucos, e a cancela reabre se aparecer um obstáculo durante o fechamento.

**[Malha](https://github.com/Vinicius-Calegari/Malha)** · React, TypeScript
Bancada de controle PID no navegador: ajuste Kp, Ki e Kd e veja um drone, um braço, um tanque e um forno reagirem. No fim, ela gera o sketch em C++ para Arduino ou ESP32 com os ganhos encontrados.
[Abrir a bancada](https://vinicius-calegari.github.io/Malha/)

### Sistemas web

| Projeto | O que é | Stack | Links |
| --- | --- | --- | --- |
| Salgados Rosilene | Encomendas para um negócio real de Ferros, com painel administrativo | React, TypeScript, Supabase | [site](https://portfolio-j8k2.onrender.com) · [código](https://github.com/Vinicius-Calegari/Portfolio/tree/salgados-rosilene) |
| ChessLab | Xadrez com todas as regras, adversário em três níveis, Elo e tabuleiro 3D | React, TypeScript, Three.js | [site](https://vinicius-calegari.github.io/ChessLab/) · [código](https://github.com/Vinicius-Calegari/ChessLab) |
| Pokédex | Os 1025 Pokémon em cartas holográficas 3D, com um brilho em GLSL para cada tipo | React, TypeScript, Three.js | [site](https://vinicius-calegari.github.io/pokedex/) · [código](https://github.com/Vinicius-Calegari/pokedex) |
| AtmosIQ | Previsão do tempo com risco de chuva e cache das consultas | React, TypeScript, Vite | [site](https://vinicius-calegari.github.io/AtmosIQ/) · [código](https://github.com/Vinicius-Calegari/AtmosIQ) |
| CapitalSync | Painel de ações e criptomoedas com API própria | C#, ASP.NET Core, JavaScript | [site](https://capitalsync-7rpj.onrender.com) · [código](https://github.com/Vinicius-Calegari/CapitalSync/tree/deploy/render-free-2026) |
| Atlas do Corpo Humano 3D | Atlas anatômico interativo com modelos 3D | JavaScript, WebGL, Vite | [site](https://atlas-corpo-humano-3d.onrender.com) · [código](https://github.com/Vinicius-Calegari/atlas-corpo-humano-3d) |
| Luciene & Mauricio | Site de casamento com confirmação de presença e área administrativa | TypeScript | [site](https://vinicius-calegari.github.io/luciene-mauricio-casamento/) · [código](https://github.com/Vinicius-Calegari/luciene-mauricio-casamento) |
| MS Barbearia | Agendamento com área do cliente e painel administrativo | PHP, MySQL | [código](https://github.com/Vinicius-Calegari/MS--Barberaria/tree/deploy/render-free-2026) |

Os sites no Render usam o plano gratuito e podem levar uns 15 s para abrir.

### Ferramentas

- **Embarcados:** ESP32 · Arduino · C++ · Bluetooth Clássico e BLE · ponte H · sensores ultrassônicos · servo
- **Interfaces:** React · React Native · TypeScript · JavaScript · HTML · CSS
- **Back-end e dados:** C# / .NET · PHP · MySQL · PostgreSQL · Supabase · APIs REST
- **Fluxo:** Git · GitHub · GitHub Actions
- **Inteligência artificial:** Claude Code · ChatGPT · GitHub Copilot · Gemini · engenharia de prompt
