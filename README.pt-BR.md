<div align="center">

<img src="docs/logo.png" alt="Logo do Muka Hub" width="110">

# Muka Hub — Marketing de Influência no Android e no iOS

**De uma planilha pesada para um só app:<br>creators, negociações em dólar e real, briefings bilíngues e aprovações entre Brasil 🇧🇷 e China 🇨🇳.**

[![Build](https://img.shields.io/github/actions/workflow/status/Jhonathan-Henrique/muka-hub-android-ios/build.yml?branch=main&style=flat-square&logo=githubactions&logoColor=white&label=Android%20%2B%20iOS)](https://github.com/Jhonathan-Henrique/muka-hub-android-ios/actions/workflows/build.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-código_único-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.12-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material_3-Design-757575?style=flat-square&logo=materialdesign&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk_26-3DDC84?style=flat-square&logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-16%2B-000000?style=flat-square&logo=apple&logoColor=white)

[English](README.md) • **Português**

[O problema](#o-problema-de-negócio) • [Telas](#telas) • [Funcionalidades](#principais-funcionalidades) • [Decisões técnicas](#decisões-técnicas) • [Arquitetura](#arquitetura) • [Como rodar](#como-rodar) • [Autor](#autor)

<img src="docs/cover.png" alt="Muka Hub: detalhes do creator, dashboard e chat da equipe" width="100%">

</div>

## Visão geral

O **Muka Hub** é um caso real de negócio. Eu trabalho na operação de marketing de influência, fazendo a ponte entre o Brasil e uma empresa na China. Toda a gestão de influenciadores era feita em uma planilha extensa do Google Sheets. Pensei e construí este app para transformar essa rotina manual em um produto ágil no celular, com um só código em Kotlin para Android e iOS.

> **Situação do projeto:** MVP funcional. Ele roda no Android e abre no simulador do iPhone. O GitHub Actions compila os dois apps, roda os testes e abre o app iOS em um simulador. Ainda não foi testado em um iPhone físico. Os dados ficam em memória e voltam ao início quando o app é fechado.

> **Dados de demonstração:** todos os creators, valores, mensagens e pessoas que aparecem no app, no código e nas fotos são **fictícios**. Este repositório não contém dados da empresa.

## O problema de negócio

A planilha "Influencer Management Tracker" tinha coluna para tudo: data, @handle, link, plataforma, nicho, seguidores, faixa de views, contato, status e histórico da negociação. Ela funcionava em um monitor grande, mas não no celular, onde a maior parte do trabalho acontece.

| Antes, na planilha | Agora, no Muka Hub |
| --- | --- |
| Rolar várias colunas para o lado no celular | Um card por creator, com busca e filtros |
| Converter dólar e real na mão a cada proposta | As duas moedas lado a lado, sempre atualizadas |
| Copiar link e número para abrir o perfil ou o WhatsApp | Um toque na página do creator |
| Procurar, colar e adaptar briefings em dois idiomas | Modelos em português e inglês, já com os dados do creator |
| Calcular que horas são do outro lado | Horário do Brasil e da China na equipe e em cada mensagem |
| Nenhuma visão rápida do orçamento | Dashboard com o total em dólar e em real |

## Telas

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/dashboard.png" width="165" alt="Dashboard com equipe, métricas e conversor de moedas"><br><sub><b>Dashboard</b></sub></td>
    <td align="center"><img src="docs/screenshots/creators.png" width="165" alt="Cards de creators com valores em dólar e real"><br><sub><b>Creators</b></sub></td>
    <td align="center"><img src="docs/screenshots/filters.png" width="165" alt="Creators filtrados por TikTok"><br><sub><b>Busca e filtros</b></sub></td>
    <td align="center"><img src="docs/screenshots/detail.png" width="165" alt="Detalhes do creator com status, nota e ações de um toque"><br><sub><b>Detalhes e ações</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/add.png" width="165" alt="Cadastro de creator convertendo real para dólar durante a digitação"><br><sub><b>Novo creator</b></sub></td>
    <td align="center"><img src="docs/screenshots/briefings.png" width="165" alt="Modelos de mensagem em português e inglês"><br><sub><b>Briefings</b></sub></td>
    <td align="center"><img src="docs/screenshots/chat.png" width="165" alt="Chat da equipe com os horários do Brasil e da China"><br><sub><b>Chat da equipe</b></sub></td>
    <td align="center"><img src="docs/screenshots/iphone.png" width="165" alt="O mesmo painel aberto em um simulador de iPhone"><br><sub><b>No iPhone</b></sub></td>
  </tr>
</table>

<div align="center"><sub>Capturas feitas em emulador Android e simulador de iPhone, com creators, valores e pessoas fictícios.</sub></div>

## Principais funcionalidades

<table>
<tr>
<th width="50%">Creators e negociação</th>
<th width="50%">Equipe e comunicação</th>
</tr>
<tr>
<td valign="top">

- Dashboard com total de creators, aceitos e orçamento em dólar e real
- Conversor USD ↔ BRL com taxa editável, usada em todos os preços do app
- Busca por @handle ou nicho
- Filtros por plataforma e status: Accepted, Negotiating, Not Interested e Email Bounced
- Valor pedido e contraproposta nas duas moedas
- Edição rápida de status e nota
- Cadastro com conversão em tempo real, que aceita @handle ou link do perfil e barra duplicados

</td>
<td valign="top">

- Perfil do Instagram ou TikTok aberto em um toque
- WhatsApp aberto com a mensagem pronta
- Briefing copiado em PT-BR ou inglês, com o nome e o valor do creator
- Mensagem bilíngue para criar o grupo da campanha
- Quatro modelos: convite, contraproposta, regras do briefing com Ad Code e follow-up de pagamento
- Equipe com bandeira, status e hora local
- Chat com destaque para @menções e os dois fusos

</td>
</tr>
</table>

## Decisões técnicas

**Por que Kotlin Multiplatform e Compose Multiplatform?** Parte do time usa Android, e grande parte da liderança usa iPhone. Dois apps nativos dobrariam o trabalho de um MVP. Com KMP, as regras de negócio **e** a interface são escritas uma vez e rodam como app nativo em cada plataforma.

- **Código compartilhado sem dependência do Android:** o `commonMain` não tem nenhum import de `android.*` ou `java.*`. Links e área de transferência usam o `LocalUriHandler` e o `LocalClipboardManager` do próprio Compose.
- **Dinheiro em centavos inteiros:** cada valor fica guardado na moeda em que foi negociado, e a outra é calculada. Isso evita acumular erro de arredondamento.
- **Moeda, data e URL em Kotlin puro:** a leitura aceita tanto `1.234,56` quanto `1,234.56`, sem `java.text`, e funciona igual no iOS.
- **Fuso horário sem biblioteca:** Brasília e China não têm horário de verão, então um deslocamento fixo resolve.
- **Poucas dependências:** Compose, Material 3, ícones do Material e Coroutines. Sem biblioteca de navegação ou de injeção de dependências.
- **Pronto para um backend:** as telas só conhecem o store, e o store só conhece as interfaces de [`Repositories.kt`](composeApp/src/commonMain/kotlin/com/muka/hub/data/Repositories.kt). Para usar Firebase ou Ktor, basta trocar as implementações no `AppGraph`.

## Arquitetura

O estado segue um só sentido: as telas observam `StateFlow` e chamam ações do store, que conversa com os repositórios.

```mermaid
flowchart LR
    A["androidApp<br/>MainActivity"] --> UI
    I["iosApp<br/>SwiftUI + Xcode"] --> UI
    subgraph S["composeApp / commonMain"]
        UI["Telas<br/>Compose Multiplatform"] -->|ações| ST["HubStore<br/>StateFlow"]
        ST -->|estado| UI
        ST <--> R["Repositórios<br/>(interfaces)"]
        R <--> M["Dados em memória<br/>(fictícios)"]
    end
    R -.->|próximo passo| F[("Firebase ou Ktor")]
```

| Área | O que foi usado |
| --- | --- |
| **Linguagem** | Kotlin 2.5, Coroutines e Flow |
| **Interface** | Compose Multiplatform 1.12 e Material 3 |
| **Plataformas** | Android (minSdk 26) e iOS 16+ |
| **Estado** | Store único com `StateFlow` e repositórios atrás de interfaces |
| **Testes** | `kotlin.test` no `commonTest`: moeda, câmbio, datas, fusos, links, métricas e filtros |
| **Build** | Gradle Kotlin DSL, version catalog, configuration cache e Android Gradle Plugin 9 |

## Estrutura de pastas

```text
composeApp/src/
├── commonMain/kotlin/com/muka/hub/   # compartilhado entre Android e iOS
│   ├── App.kt                        # abas, navegação e avisos
│   ├── model/                        # Creator, Money, TeamMember, ChatMessage
│   ├── data/                         # repositórios, dados fictícios e briefings
│   ├── state/                        # HubStore, métricas e filtros
│   ├── util/                         # moeda, datas, fusos e links
│   └── ui/                           # tema, componentes e telas
├── commonTest/                       # testes da lógica
└── iosMain/                          # ponte para o Swift

androidApp/                           # entrada do app Android, manifesto e ícone
iosApp/                               # projeto Xcode (Swift)
docs/                                 # logo, capa e fotos
```

O `androidApp` é um módulo separado porque o Android Gradle Plugin 9 exige que o app fique fora do código multiplataforma.

## Como rodar

```bash
git clone https://github.com/Jhonathan-Henrique/muka-hub-android-ios.git
```

### Android

**Você precisa de:** Android Studio recente, com o Android SDK 37.

Abra a pasta no Android Studio, escolha **androidApp** e clique em **Run ▶**. Ou use o terminal, com JDK 17 ou mais novo:

```bash
./gradlew :androidApp:assembleDebug
```

> Se o projeto estiver em uma pasta do OneDrive, o resultado do build vai para `.mukahub-build`, na sua pasta de usuário, porque a sincronização bloqueia os arquivos e quebra o build.

### iOS

**Você precisa de:** um Mac com Xcode 16 ou mais novo, JDK 17+ e o Android SDK, que o Gradle usa para configurar o projeto.

1. Abra a pasta uma vez no Android Studio para configurar o SDK.
2. Abra `iosApp/iosApp.xcodeproj` no Xcode.
3. Para um iPhone físico, preencha `TEAM_ID` em `iosApp/Configuration/Config.xcconfig`.
4. Escolha um simulador ou iPhone e clique em **Run**. O Xcode chama o Gradle para gerar o framework compartilhado.

### Testes

```bash
./gradlew :composeApp:testAndroidHostTest
```

## Próximos passos

- [x] Gerar o app iOS com o Xcode e abrir em um simulador
- [ ] Testar todas as telas em um iPhone físico
- [ ] Persistência real e sincronização com Firebase ou um backend em Ktor
- [ ] Login, para cada pessoa escrever no chat com a própria conta
- [ ] Importar a planilha atual
- [ ] Notificações de aprovação
- [ ] Cotação do dólar em tempo real por API

## Autor

**Jhonathan Henrique** — Engenheiro de Software | Desenvolvedor Android

[![GitHub](https://img.shields.io/badge/GitHub-Jhonathan--Henrique-181717?style=flat-square&logo=github&logoColor=white)](https://github.com/Jhonathan-Henrique)
[![Portfólio](https://img.shields.io/badge/Portfólio-site-1D4ED8?style=flat-square&logo=googlechrome&logoColor=white)](https://jhonathan-henrique.github.io/jhonathan-portfolio/)
