# 🚀 Guia Prático de Publicação no GitHub (Pasta `projeto`)

Este guia orienta o fluxo de trabalho no terminal Linux para inicializar o controle de versão Git **exclusivamente dentro da pasta `projeto/`** do sistema **IFList**, realizando a publicação com **Commits Atômicos**.

---

## 🔨 Passo a Passo no Terminal Linux

Abra o terminal e navegue **diretamente para a pasta `projeto`**:

```bash
cd /var/www/html/projeto-iflist/projeto
```

---

### 1. Inicializar o Repositório Git na pasta `projeto`
```bash
git init
git branch -M main
```

---

### 2. Primeiro Commit: Configurações e Banco de Dados (Chore)
```bash
git add .gitignore database_schema.sql
git commit -m "chore: adiciona .gitignore e script DDL do banco de dados relacional"
```

---

### 3. Segundo Commit: Documentação e README (Docs)
```bash
git add README.md docs/
git commit -m "docs: adiciona README.md e documentacao do projeto"
```

---

### 4. Terceiro Commit: Configuração do Gradle e Manifesto Android (Chore/Gradle)
```bash
git add build.gradle.kts settings.gradle.kts app/build.gradle.kts app/src/main/AndroidManifest.xml
git commit -m "chore(gradle): configura dependencias do Kotlin, Room, Hilt e Compose"
```

---

### 5. Quarto Commit: Camada Domain - Modelos e Casos de Uso (Feat)
```bash
git add app/src/main/java/com/murilo/appcompras/domain/
git commit -m "feat(domain): implementa modelos e use cases de rateio e atribuicao"
```

---

### 6. Quinto Commit: Camada Data - Room SQLite e Repositórios (Feat)
```bash
git add app/src/main/java/com/murilo/appcompras/data/ app/src/main/java/com/murilo/appcompras/di/
git commit -m "feat(data): adiciona persistencia Room offline-first e injecao de dependencia"
```

---

### 7. Sexto Commit: Camada UI - Jetpack Compose e ViewModels (Feat)
```bash
git add app/src/main/java/com/murilo/appcompras/ui/ app/src/main/java/com/murilo/appcompras/IFListApplication.kt app/src/main/java/com/murilo/appcompras/MainActivity.kt
git commit -m "feat(ui): implementa interface grafica reativa com Compose e viewmodels"
```

---

### 8. Sétimo Commit: Suíte de Testes Unitários (Test)
```bash
git add app/src/test/
git commit -m "test: adiciona testes unitarios para rateio de dizimas e atribuicao de itens"
```

---

### 9. Conectar e Enviar para o GitHub Remote
Substitua `SeuUsuario` e `nome-do-projeto` pela URL do seu repositório remoto:

```bash
git remote add origin https://github.com/SeuUsuario/projeto-iflist.git
git push -u origin main
```
