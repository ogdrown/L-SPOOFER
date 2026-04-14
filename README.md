# FakeGPS Spoofer 📍

Um aplicativo Android moderno desenvolvido em **Kotlin** e **Jetpack Compose** que permite simular (spoof) a localização GPS do seu dispositivo de forma simples e eficaz, **sem necessidade de acesso Root**.

O aplicativo utiliza a funcionalidade nativa de provedor de localização de teste (Mock Location) do Android, rodando um serviço em primeiro plano (Foreground Service) para manter a localização simulada ativa em todo o sistema.

## 🚀 Funcionalidades

- **Inserção Direta de Coordenadas**: Insira rapidamente a Latitude e Longitude desejadas, incluindo suporte inteligente a colagem de coordenadas.
- **Sem Necessidade de Root**: Utiliza a função "Selecionar app de local fictício" nas Opções de Desenvolvedor do Android.
- **Serviço em Primeiro Plano (Foreground Service)**: Mantém a localização alterada ativa de forma estável, mesmo quando o aplicativo está em segundo plano.
- **Design Moderno**: Interface construída inteiramente com Jetpack Compose e Material Design 3.

## 🛠️ Tecnologias Utilizadas

- **Kotlin**
- **Jetpack Compose** (UI Toolkit)
- **Material Design 3**
- **Android Location Services** (`play-services-location`)
- **Coroutines & ViewModels** para gerenciamento de estado assíncrono

## 📱 Como Configurar e Usar no Dispositivo

Para que o aplicativo consiga simular a localização no seu dispositivo Android, siga estes passos:

1. Vá em **Configurações > Sobre o telefone**.
2. Toque 7 vezes em **Número da versão** (ou Versão da MIUI/Build Number) para ativar as **Opções de Desenvolvedor**.
3. Volte, acesse as **Opções de Desenvolvedor** (geralmente em Sistema).
4. Procure pela opção **"Selecionar app de local fictício"** (ou *Select mock location app*).
5. Selecione o **SpooferAndroid** (ou FakeGPS Spoofer) na lista.
6. Abra o aplicativo, insira as coordenadas desejadas e inicie a simulação!

## ⚙️ Configuração do Projeto (Desenvolvimento)

Para rodar o projeto localmente no Android Studio:

1. Clone este repositório.
2. Sincronize o projeto com os arquivos Gradle.
3. Execute no emulador ou no seu dispositivo físico.

## �‍💻 Autor

Desenvolvido por **Drown**.

## �📄 Licença

Este projeto é destinado para fins educacionais e de desenvolvimento. Verifique as leis e termos de serviço locais ao utilizar ferramentas de alteração de localização em outros aplicativos.
