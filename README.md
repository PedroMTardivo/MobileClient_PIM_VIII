# PIM VIII - Aplicativo de Streaming de Conteúdo

Este é um aplicativo Android desenvolvido como parte do projeto PIM VIII. Ele permite aos usuários gerenciar "criadores" de conteúdo e seus respectivos "conteúdos" de mídia (como áudio e vídeo), incluindo o upload de arquivos e a capacidade de streaming.

## Funcionalidades Principais

*   Gerenciamento de Criadores:
    *   Visualizar lista de criadores.
    *   Adicionar novos criadores.
    *   Excluir criadores existentes.
    *   Visualizar a contagem de conteúdos por criador (requer que a API forneça este dado).
*   Gerenciamento de Conteúdos por Criador:
    *   Visualizar lista de conteúdos para um criador específico.
    *   Adicionar novo conteúdo (título, tipo).
    *   Anexar/Fazer upload de arquivos de mídia para um conteúdo.
    *   Editar informações do conteúdo.
    *   Excluir conteúdos.
*   Streaming de Mídia:
    *   Reproduzir conteúdos de áudio/vídeo que possuem um arquivo de mídia associado.

## Tecnologias Utilizadas

**Frontend (Aplicativo Android):**

*   **Linguagem:** Java
*   **IDE:** Android Studio
*   **Principais Bibliotecas:**
    *   Retrofit 2: Para chamadas de API HTTP.
    *   Gson: Para serialização/desserialização de JSON.
    *   RecyclerView: Para exibição eficiente de listas.
    *   Material Components for Android: Para componentes de UI modernos (FloatingActionButton, SwipeRefreshLayout, etc.).
    *   OkHttp: Como cliente HTTP para Retrofit.

## Configuração e Execução

### 1. Backend API

1.  **Clone/Obtenha o projeto da API C#.**
2.  **Abra o projeto** em sua IDE C# preferida (ex: Visual Studio).
3.  **Execute a API.** Ela deverá iniciar em um endereço local (ex: `http://localhost:5011` ou `https://localhost:7001`). Anote este endereço e porta.
### 2. Aplicativo Android

1.  **Clone/Obtenha este projeto Android.**
2.  **Abra o projeto no Android Studio.**
3.  **Atualize o Endereço Base da API:**
    *   Navegue até o arquivo: `app/src/main/java/com/example/pim_viii/utils/Constants.java`
    *   Modifique a linha `public static final String BASE_URL = "...";` para apontar para sua API:
        *   **Para Emulador Android (API rodando no mesmo PC):**
            ```java
            public static final String BASE_URL = "http://10.0.2.2:PORTA_DA_SUA_API/";
            // Ex: public static final String BASE_URL = "http://10.0.2.2:5011/";
            ```
        *   **Para Dispositivo Físico (usando ngrok):**
            1.  No seu PC, exponha sua API local usando [ngrok](https://ngrok.com/): `ngrok http PORTA_DA_SUA_API`
            2.  Copie o URL "Forwarding" fornecido pelo ngrok (ex: `https://seu-subdominio.ngrok-free.app`).
            3.  Atualize no `Constants.java`:
                ```java
                public static final String BASE_URL = "https://seu-subdominio.ngrok-free.app/";
                ```
        *   **Para Dispositivo Físico (PC e Celular na mesma rede Wi-Fi):**
            1.  Descubra o endereço IP local do seu PC na rede Wi-Fi (ex: `192.168.1.10`).
            2.  Atualize no `Constants.java`:
                ```java
                public static final String BASE_URL = "http://SEU_IP_LOCAL_DO_PC:PORTA_DA_SUA_API/";
                ```
            3.  Certifique-se de que o firewall do seu PC permite conexões de entrada na porta da API.

4.  **Rodando o Aplicativo:**
    *   Certifique-se de que sua API Backend está rodando e acessível pelo `BASE_URL` configurado.
    *   No Android Studio:
        *   **Para Emulador:** Selecione um emulador AVD e clique em "Run 'app'" (▶️).
        *   **Para Dispositivo Físico:**
            1.  Ative as "Opções do desenvolvedor" e a "Depuração USB" no seu celular.
            2.  Conecte o celular ao PC via USB e autorize a depuração.
            3.  Selecione seu celular na lista de dispositivos no Android Studio.
            4.  Clique em "Run 'app'" (▶️).

## Estrutura do Projeto (Android App - Simplificada)

*   `models/`: Contém as classes de dados (POJOs) como `Criador.java`, `Conteudo.java`, `ApiResponse.java`.
*   `services/`:
    *   `StreamingApiService.java`: Interface Retrofit definindo os endpoints da API.
    *   `ApiClient.java` / `NetworkService.java`: Classes para configurar e fornecer a instância do serviço Retrofit.
*   `ui/`:
    *   `CriadorAdapter.java`, `ConteudoAdapter.java`: Adapters para os RecyclerViews.
    *   `MainActivity.java`: Activity principal que hospeda os fragmentos.
    *   `MediaPlayerActivity.java`: Activity para reproduzir a mídia.
*   `fragments/`:
    *   `CriadoresFragment.java`: Lógica da UI para a tela de listagem e gerenciamento de criadores.
    *   `ConteudosFragment.java`: Lógica da UI para a tela de listagem e gerenciamento de conteúdos de um criador.
*   `utils/`:
    *   `Constants.java`: Define constantes globais como a `BASE_URL`.
*   `res/layout/`: Arquivos XML que definem as interfaces de usuário das activities e fragments, e os itens das listas.
*   `AndroidManifest.xml`: Arquivo de manifesto do aplicativo, onde permissões, activities, etc., são declaradas.

## Como Usar (Básico)

1.  A tela inicial lista os "Criadores".
2.  Use o botão flutuante (+) para adicionar um novo "Criador".
3.  Toque em um "Criador" na lista para ver seus "Conteúdos".
4.  Na tela de "Conteúdos", use o botão flutuante (+) para adicionar um novo "Conteúdo", incluindo a seleção de um arquivo de mídia.
5.  Toque em um "Conteúdo" que tenha um arquivo associado para tentar reproduzi-lo na `MediaPlayerActivity`.

---

