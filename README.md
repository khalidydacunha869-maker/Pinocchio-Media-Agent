# Pinocchio Media Agent — pré-versão 0.1

Aplicação Android nativa em Kotlin para Android 8.0+ (testar inicialmente no Redmi com Android 14).

## O que esta versão faz
- Permite ao administrador selecionar uma pasta através do seletor oficial do Android.
- Guarda a autorização de leitura da pasta.
- Analisa subpastas e identifica vídeos MP4, MKV, AVI, MOV, M4V, WEBM, 3GP e TS.
- Mostra nomes e tamanhos dos ficheiros.

## O que ainda NÃO faz
- Não se liga ao servidor Termux.
- Não transfere nem publica ficheiros pela internet.
- Não executa sincronização em segundo plano.
- Não confirma pagamentos nem controla o WhatsApp.

Essas funções dependem da próxima etapa: definir a API autenticada do servidor principal e o transporte seguro entre os dois telemóveis.

## Compilar no GitHub
1. Crie um repositório GitHub vazio.
2. Envie todo o conteúdo desta pasta para a raiz do repositório.
3. Abra Actions e execute `Build Pinocchio Media Agent APK` (ou aguarde o build após push).
4. Abra a execução concluída e descarregue o artefacto `Pinocchio-Media-Agent-debug`.
5. Extraia o ZIP do artefacto e instale `app-debug.apk` no Redmi.

O APK debug é para testes. Para distribuição final, será criada uma chave de assinatura e um build release.
