# 🛒 IFList — Gestão Econômica Colaborativa e Rateio Inteligente

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.5.4-4285F4?style=for-the-badge&logo=android&logoColor=white)
![Android](https://img.shields.io/badge/Android-Native-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Room Database](https://img.shields.io/badge/Room-Offline--First-4285F4?style=for-the-badge&logo=sqlite&logoColor=white)
![Clean Architecture](https://img.shields.io/badge/Architecture-Clean%20%2B%20MVVM-FF6F00?style=for-the-badge)
![Dagger Hilt](https://img.shields.io/badge/DI-Dagger%20Hilt-009688?style=for-the-badge)
![IFFar](https://img.shields.io/badge/Academic-IFFar-006633?style=for-the-badge)

> **Aplicativo Android Nativo** desenvolvido por **Murilo** no **Instituto Federal Farroupilha (IFFar)**. Solução completa de gestão colaborativa de compras, eventos sociais e divisão de custos com funcionamento **Offline-First**, sincronização resiliente em tempo real (WebSockets) e motor financeiro com repasse justo de dízimas de arredondamento.

---

## 📌 Visão Geral do Problema & Solução

Organizar compras em grupo, churrascos ou viagens costuma gerar dois grandes problemas:
1. **Perda de Conectividade em Supermercados:** Falha de sinal de celular durante a edição da lista de compras.
2. **Injustiça ou Complexidade no Rateio Financeiro:** Cálculos manuais imprecisos com dízimas periódicas de centavos e falta de transparência nas cobranças.

O **IFList** resolve essas dores através de uma arquitetura robusta baseada em **Offline-First** (persistência SQLite via Room local) e um motor financeiro determinístico que realiza o cálculo exato do rateio, gera o payload **Pix Copia e Cola / QR Code** para acerto de contas e mantém comunicação contextual em tempo real via **WebSockets**.

---

## 🚀 Funcionalidades de Destaque & Regras de Negócio

### 🔄 Dual Mode (Dois Modos de Operação)
- **Compra Centralizada (Foco Financeiro):** Inserção de preços em tempo real no mercado, fechamento de carrinho e rateio automático entre os membros do grupo.
- **Mesa Partilhada (Foco Logístico):** Atribuição de itens para eventos colaborativos (ex: potluck/churrasco), checklist individual e aviso imediato no chat.

### 💰 Rateio Financeiro Inteligente (RN03, RN05, RN08)
- **Filtro de Compra Reais (RN03):** O rateio considera exclusivamente itens marcados como comprados e com preço definido.
- **Divisão Proporcional Justa (RN05):** Rateio entre membros ativos com permissão de exclusão pré-fechamento.
- **Tratamento de Dízimas e Centavos (RN08):** Sobra de divisões não exatas de centavos (ex: R$ 10,00 ÷ 3 = R$ 3,33 com R$ 0,01 remanescente) é atribuída automaticamente ao criador/admin da lista para evitar perdas acumuladas.
- **Cobrança Instantânea Pix:** Geração do QR Code e código Copia e Cola Pix diretamente na tela do app.

### 🔒 Atribuição Exclusiva & Alerta Pré-Evento (RN01, RN04, RN09)
- **Bloqueio "Eu levo" (RN01):** Um item atribuído fica bloqueado para outros usuários.
- **Permissão de Alteração (RN04):** Apenas o responsável ou o Admin do grupo pode desmarcar/alterar o item.
- **Alerta de Desistência < 24h (RN09):** Se um usuário desmarcar um item a menos de 24h do evento, um alerta automático de sistema é emitido no chat do grupo.

### ⚡ Offline-First & Realtime Chat
- **Gravação Local Instantânea:** Todas as ações acontecem no banco SQLite Room sem latência.
- **Sincronização por Timestamp (RN06):** Resolução automática de concorrência baseada na marcação de tempo mais recente.
- **Chat Contextual:** Comunicação direta por lista via WebSockets com registro local.

---

## 🛠️ Tech Stack

- **Linguagem:** Kotlin 1.9.22
- **UI Framework:** Jetpack Compose (Material Design 3)
- **Persistência Local:** Room Database (SQLite)
- **Injeção de Dependência:** Dagger Hilt
- **Comunicação de Rede:** Retrofit 2, OkHttp 4, WebSockets
- **Assincronismo:** Kotlin Coroutines & Flow
- **Testes Unitários:** JUnit 4, MockK, Coroutines Test
- **Banco Relacional DDL:** SQL (DDL em `database_schema.sql`)

---

## 💻 Como Rodar o Projeto Localmente

### Pré-requisitos
- **Android Studio** Hedgehog (2023.1.1) ou superior.
- **JDK 17** instalado e configurado (`JAVA_HOME`).
- **Android SDK** API 34.

### Passo a Passo

1. **Clonar o Repositório:**
   ```bash
   git clone https://github.com/SeuUsuario/projeto-iflist.git
   cd projeto-iflist/projeto
   ```

2. **Compilar e Rodar os Testes Unitários via Terminal (Linux):**
   ```bash
   ./gradlew test
   ```

3. **Executar no Emulador ou Dispositivo Físico:**
   Abra a pasta `projeto/` no Android Studio e clique em **Run 'app'** (`Shift + F10`).

---

## 🗄️ Modelo Relacional do Banco de Dados

O repositório inclui a especificação SQL completa do banco de dados relacional no arquivo [`database_schema.sql`](file:///var/www/html/projeto-iflist/projeto/database_schema.sql), contendo as tabelas:
- `users`: Cadastro de usuários e perfis.
- `groups` e `group_members`: Estrutura de grupos e associações.
- `shopping_lists`: Listas de compras com suporte aos modos `COMPRA_CENTRALIZADA` e `MESA_PARTILHADA`.
- `list_items`: Itens da lista com precificação e controle de atribuição.
- `chat_messages`: Histórico de conversas contextuais e alertas de sistema.
- `debt_splits`: Registros de acerto de contas e payloads Pix.

---

## 🧪 Suíte de Testes Unitários

As regras financeiras (Rateio e dízimas) e de atribuição restrita possuem 100% de cobertura nos Casos de Uso principais:
- `CalculateDebtSplitUseCaseTest.kt`: Validação do rateio exato, exclusão de itens não comprados (RN03) e repasse de dízimas de centavos ao admin (RN08).
- `AssignItemUseCaseTest.kt`: Validação de atribuição exclusiva (RN01), alteração restrita (RN04) e emissão de alerta pré-evento < 24h (RN09).

---

## 👨‍💻 Autor

Desenvolvido por **Murilo**  
Estudante de Análise e Desenvolvimento de Sistemas / Ciência da Computação — **Instituto Federal Farroupilha (IFFar)**.  
*Projeto parte do portfólio acadêmico e de arquitetura de software.*
