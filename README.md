# LCD-01 • 1.10

Launcher Android nativo, desenhado em pixels, sem anúncios ou bibliotecas externas. A única conexão de rede é a atualização manual pelo menu Ajustes.

## Uso
- Instale `LCD-01-v1.0.apk`, abra e, em Ajustes > Trocar launcher, escolha LCD-01 como tela inicial (a tela de seleção varia conforme o Android/MIUI).
- APPS abre a lista alfabetizada, paginada, pesquisável. Segure um app para fixar/desafixar; segure um favorito para movê-lo ao início ou remover o atalho. Nenhum app é removido do celular.
- ROT no canto superior direito alterna retrato/paisagem independentemente do ajuste de rotação global, somente para o launcher.
- Ajustes: quatro cores (verde, âmbar, ciano, cinza), inverter contraste (LED sobre fundo escuro), relógio 12/24h, data, grade/lista de favoritos. Use os botões < > para avançar nas páginas ou deslize.
- MSG/AVISOS abre uma bandeja própria. Para ver as contagens, conceda **Acesso às notificações** nas configurações do sistema. Por padrão, mostra apenas app e quantidade; títulos são opcionais e mantidos só em memória. Tocar abre a notificação/app respectivo. A bandeja nativa pode ser acessada deslizando a partir da borda superior.
- Para retornar ao launcher antigo, Ajustes > Trocar launcher.

## Desempenho e privacidade
Java Android framework, uma View Canvas sem antialiasing, fonte 5×7 desenhada em bits, ícones ditherizados para 16×16 com cache limitado de 72 entradas, nenhuma imagem de fundo, nenhuma animação contínua, nenhum polling de rede; relógio por broadcast de minuto, indexação de apps fora da thread principal, cache descartável sob pressão de memória. Único serviço é o listener opcional de notificações vinculado pelo Android. Nenhum dado de notificação persistido; preferências apenas locais. Nenhuma permissão de internet. O app usa RAM normal do runtime Android; o consumo real precisa ser medido no aparelho.

## Build
Android 8+ (API 26), target 34, compilado com SDK 35. O script usa aapt2, ECJ, d8 e apksigner; informe `ANDROID_BUILD_TOOLS`, `ANDROID_PLATFORM_JAR`, `ECJ_JAR` se seu SDK não conta com o toolchain padrão usado neste projeto. O script gera chave local nova se não houver `.signing/keystore.p12`; não compartilhe a chave. A chave que assinou esta versão fica separada do ZIP de fontes e precisa ser conservada para updates.

## Verificação da versão distribuída
Compilação, DEX, empacotamento, alinhamento, assinatura APK v2/v3 e manifesto verificados. A atividade HOME/DEFAULT e LAUNCHER foram conferidas no manifesto compilado. APK de aproximadamente 61 KB (60,5 KiB). Não havia emulador Android nesta máquina; instalação, comportamento MIUI e consumo de RAM não foram medidos em dispositivo físico. O próximo teste recomendado é abrir o app, escolher como padrão, abrir um app, alternar orientação, tocar no relógio/avisos e conceder a permissão opcional quando desejada.

## 1.1

- Atualização direta da 1.0, preserva preferências, atalhos e assinatura.
- Tela cheia: opção nos ajustes esconde barra de navegação (inclusive os botões de voltar, início e recentes); deslize a borda para restaurar temporariamente. Não altera configuração global.
- Lista de apps: nomes filtrados apenas ao pesquisar/indexar; fonte pixelada desenhada em blocos de bitmap reutilizáveis; ícones 16×16 decodificados fora da interface, em lote, com placeholder imediato e preparação da página seguinte. Cache de texto limitado a 112 KiB de bitmaps mais cache de ícones (96×16×16×4 bytes, até ~96 KiB); descartados sob pressão de memória. Não há animação/polling.
- ARQUIVOS, NOTAS e ALARME são três chaves OFF por padrão nos ajustes. Quando habilitadas, aparecem como atalhos na tela inicial, sem trabalho contínuo.
- Arquivos: concede acesso de leitura à pasta escolhida via seletor padrão Android (SAF). Lista apenas a pasta aberta, sob demanda, permite subir/descer diretórios e abre arquivos em apps compatíveis. Nenhum acesso amplo ao armazenamento, edição, exclusão ou rede. A troca de pasta revoga a concessão anterior quando possível.
- Notas: capítulos nomeáveis, texto livre e listas com checkboxes persistem localmente; o seletor mostra os capítulos. Salva automaticamente; exclusões locais explícitas pedem confirmação. Rotação mantém dados.
- Alarme: um horário por vez (hoje ou amanhã), `AlarmManager.setAlarmClock()`, sem serviços ou loops. Atingido o horário, o Android mostra e toca uma notificação no canal Alarme LCD-01, com opção Parar. Em Android 12+ pode precisar de acesso a alarmes exatos; a partir do Android 13 é preciso permitir notificações. Volume, não perturbe, canal e restrições do sistema podem afetar o som. Esta versão não reagenda após reiniciar o telefone; reagende se reiniciar. Desativar o módulo cancela o alarme após confirmação.

A compilação e a assinatura da 1.1 foram conferidas; mesmo certificado da 1.0 e versionCode 2. A execução, desempenho de rolagem e disparo de alarmes precisam de confirmação no aparelho. Nenhuma permissão de Internet.

## 1.2

Corrige o modo imersivo: o conteúdo LCD desenha até as bordas e até a área do recorte da câmera; cabeçalho e alvos de toque respeitam a área segura do recorte. A faixa acima do cabeçalho usa a mesma tinta LCD; as demais bordas usam a cor de fundo escolhida. Em TELA CHEIA, a barra superior e a navegação são ocultadas juntas, podendo ser reveladas temporariamente ao deslizar a borda. Fora da tela cheia, ambas usam a paleta escolhida, com ícones do sistema claros/escuros conforme o contraste. Os módulos preservam a área do teclado. Nenhuma alteração global do Android. O tratamento é específico para as APIs legadas 26–29 e modernas 30+. A implementação foi compilada e conferida; a aparência das bordas no MIUI precisa de teste físico. Código e assinatura da 1.1 preservados.

## 1.3 — Atualizações manuais

Em Ajustes > Buscar atualização, o aplicativo consulta uma vez a última release estável do repositório oficial `https://github.com/mopemusic/lcd-01`, exibe a versão e o tamanho. Não há consultas automáticas, telemetria, contas, sincronização ou conexão fora do atualizador. Se houver atualização, a pessoa precisa confirmar o download. O APK é recebido em cache privado (limite 32 MiB), com tamanho e SHA-256 verificados; o pacote precisa ter exatamente o mesmo identificador, versão indicada, versionCode superior e o certificado de assinatura da versão instalada. Se faltar a permissão de instalar apps, abre a configuração apropriada do Android. A confirmação final sempre ocorre no instalador nativo. Não instala silenciosamente. O download pode ser cancelado.

### Publicação de novas versões

1. Atualizar `android:versionCode` (sempre crescente) e `android:versionName` no manifesto; alterar o nome do APK em `build-apk.sh`. Compilar com a **mesma chave de assinatura privada** mantida fora do Git. Nunca publicar `.signing/`, arquivos de chave ou senhas.
2. Executar `python3 release-manifest.py mopemusic/lcd-01 dist/LCD-01-vX.Y.apk --aapt2 /caminho/aapt2 --out dist/update.json`. O script gera `update.json` e `release-notes.txt` a partir dos bytes finais do APK assinado; o JSON é uma referência de publicação, não precisa ser publicado.
3. Criar release estável tag `vX.Y` no repositório. Nome exato do arquivo anexado: `LCD-01-vX.Y.apk`. Colocar as duas linhas `LCD_VERSION_CODE=` e `LCD_SHA256=` do arquivo `release-notes.txt` **como linhas independentes** no corpo da release. É permitido texto adicional, mas não duplicar esses marcadores. Publicar somente após o APK estar anexado. Não usar prerelease/draft para a versão estável.
4. O atualizador valida o endpoint fixo `https://api.github.com/repos/mopemusic/lcd-01/releases/latest`, tag, metadados, nome/caminho do asset, versão e digest do GitHub quando disponível. Redireciona downloads HTTPS somente a domínios de assets do GitHub previstos. A versão publicada deverá mostrar “Você já tem a última versão” ao verificar.

SDK Android 8+; nenhuma biblioteca de terceiros. Para compilar em outro ambiente, configure `ANDROID_BUILD_TOOLS` (diretório com aapt2/d8/apksigner/zipalign), `ANDROID_PLATFORM_JAR` (android.jar da API 35), `ECJ_JAR` (Eclipse Java Compiler). A chave de release existente precisa ser fornecida localmente em `.signing/`; uma chave nova gera um APK independente que não pode atualizar as versões oficiais.

Teste desta versão: compilação, estrutura, manifesto, assinatura original e metadados de release verificados. A consulta API real depende de a release estar publicada; a instalação via Package Installer e a aparência MIUI ainda requerem teste físico.

## 1.4 — Áreas seguras e espaçamento

O fundo continua preenchendo a tela inteira, mas a interface tem margem horizontal, margem inferior para cantos arredondados e área segura adicional para o recorte da câmera. Em Android 12+ a margem considera o raio dos cantos quando informado pelo sistema. Em modo imersivo a margem inferior é de pelo menos 19 dp, além do espaço interno do botão, e o rodapé tem botões mais altos. Os rótulos mantêm a forma completa quando há espaço e só usam nomes curtos em telas muito estreitas. Os atalhos opcionais têm uma divisão e área de toque maiores; favoritos aproveitam melhor a altura sem mudar a estrutura. A mesma margem se aplica às telas de apps, ajustes, avisos e módulos, inclusive atualização e orientação horizontal. Nenhuma preferência, assinatura, permissão ou mecanismo de atualização alterados.

## 1.5 — Correção de compatibilidade do atualizador

O APK parcial recebe extensão `.apk` para facilitar leitura pelo PackageManager de fabricantes; hash, tamanho, nome de pacote, versionCode superior, nome da versão e certificado da instalação atual continuam obrigatórios. A consulta de certificados usa as formas moderna e legada do Android quando necessário. O caminho principal usa uma sessão `PackageInstaller`, com `base.apk` copiado para o instalador nativo, em vez de depender do resolvedor de intents de arquivo. A confirmação do Android é obrigatória; nada é instalado silenciosamente. O retorno da sessão informa cancelamento, conflito, bloqueio, incompatibilidade, espaço insuficiente e outros erros; se o Android não retornar a confirmação, a interface permite tentar novamente. O instalador alternativo usa `ACTION_INSTALL_PACKAGE` e URI de leitura, e a opção SALVAR APK VERIFICADO permite ao usuário escolher um arquivo de destino pelo seletor de documentos para instalar manualmente. Todas as opções revalidam o APK e respeitam permissões do Android. O download agora informa falhas específicas de tamanho, hash, conexão HTTPS e status HTTP. A tela de atualização é rolável em paisagem. Nenhuma alteração de permissões, assinatura, URL de atualização ou módulos do launcher.

Diagnóstico: a URL pública do APK 1.4 retornou os 127467 bytes esperados e SHA-256 idêntico ao artefato original após redirecionamento ao CDN do GitHub. O arquivo publicado é íntegro. O erro específico no MIUI não foi reproduzido porque não havia dispositivo/emulador Android; a sessão nova e o fluxo alternativo requerem confirmação física.

## 1.6 — Alarme no relógio

Quando o módulo ALARME está ativado nos ajustes, um sininho 1-bit aparece no canto do relógio: contorno quando não há horário programado, preenchido quando há alarme futuro. Tocar no sininho abre diretamente a tela de alarme. O atalho duplicado no rodapé foi removido; Arquivos e Notas continuam opcionais. Se ALARME estiver desativado nos ajustes, não há sininho nem execução adicional. A geometria reserva espaço para o símbolo e área de toque de aproximadamente 45 dp, adaptando o relógio a telas horizontais menores. O atualizador, permissões e assinatura da versão anterior permanecem iguais.

## 1.7 — Controle de brilho no topo

Na faixa superior livre do modo imersivo em retrato, o sol e slider 1-bit aparecem exclusivamente do lado esquerdo, até antes do recorte da câmera. O controle só aparece se houver espaço suficiente; a borda física superior fica livre para o gesto do sistema. Toque ou arraste horizontalmente e solte para definir o brilho do Android; arrastar verticalmente não altera brilho. A prévia durante o arraste usa apenas a janela, se já autorizado e modo manual; a escrita global ocorre uma única vez na soltura. A permissão especial `WRITE_SETTINGS` é solicitada somente quando o usuário tenta ajustar o brilho, e a mudança do brilho automático para manual exige confirmação explícita. Não há polling, serviço ou trabalho de brilho em segundo plano; as alterações externas são observadas somente enquanto o launcher está visível. O atualizador, alarme e demais módulos permanecem inalterados.

## 1.8 — Brilho e navegação dos avisos

O slider usa a transferência perceptual HLG bidirecional do Android 10, em vez de mapear o brilho bruto linearmente: a posição acompanha o valor Android após mudanças externas. A faixa de brilho tenta ler mínimo/máximo dos recursos de configuração do aparelho e usa a faixa pública 1–255 quando esses recursos não estão disponíveis, sem APIs privilegiadas ou reflexão; não usa zero. MIUI pode alterar os limites ou a curva, portanto a equivalência exata com a gaveta Xiaomi precisa de teste no aparelho. Observação de mudanças somente enquanto launcher visível, permissão e consentimento de modo manual continuam iguais. Referência: Android Open Source Project, `packages/SettingsLib/src/com/android/settingslib/display/BrightnessUtils.java` (Android 10, Apache 2.0).

Avisos individuais (em vez de agrupados), deslize para a esquerda para dispensar somente notificações que o Android diz serem dispensáveis; as persistentes não são canceladas. Deslize para a direita para abrir a ação original da notificação quando disponível. Toque expande/recolhe título e texto que o Android fornece, sem abrir aplicativo; deslize verticalmente para rolar mesmo o texto expandido. Pressionar e segurar abre um menu alternativo. A tela expõe ações de acessibilidade para os avisos visíveis. Textos expandidos ficam em memória apenas durante a visualização e não são gravados; conteúdo não exibido se o aparelho está bloqueado.

Na home, os módulos opcionais Arquivos à esquerda e Notas à direita aparecem como abas com ícones 1-bit. Toque ou deslize a home em direção ao módulo (dedo para a direita abre Arquivos; dedo para a esquerda abre Notas), sem roubar os gestos verticais. A engrenagem de Ajustes fica no topo direito da faixa segura, acima da bateria; quando essa faixa não existe, o botão Ajustes continua na barra inferior. Sem novas permissões.

## 1.9 — Sentido da aba Arquivos

Ao tocar a aba Arquivos ou deslizar a home para a direita, a tela Arquivos entra pela esquerda e a home sai pela direita. Ao retornar da raiz (pelo botão LCD ou Voltar), Arquivos sai pela esquerda e a home entra pela direita. Usa apenas quatro translações nativas curtas de 180 ms, sem nova animação contínua ou trabalho em segundo plano. Notas, alarme, gestos e demais funções ficam inalterados.

As abas laterais de Arquivos e Notas agora são quadrados de contorno com três lados, espelhados, abertos para a borda útil da tela. Ficam inteiramente nas margens preexistentes, sem reduzir a largura do relógio ou dos favoritos. A área de toque é maior na vertical, sem sobrepor os cartões; o gesto horizontal continua disponível na home inteira, sem excluir gestos do Android.

Correção de brilho MIUI: a documentação oficial da Xiaomi informa que versões Android P–S podem usar níveis de brilho bruto acima de 255 (1023, 2047, 4095 ou 8192, conforme tela). A versão anterior limitava a leitura/escrita a 255. A nova versão aceita valores estendidos documentados quando informados pelos recursos de um Xiaomi Android P–S (ou confirmados por leitura estendida); também aprende, temporariamente, valores maiores que 255 realmente lidos da configuração do sistema; o máximo exato pode ser salvo explicitamente em Ajustes > Calibrar brilho, após colocar o controle original do Android no máximo e desligar o brilho automático e economia de bateria. O diálogo exibe o valor bruto lido e os recursos do aparelho. A calibração é local, não altera o brilho, é reversível por Restaurar padrão e mantém mínimo positivo. Não usa reflexão ou APIs privadas. A prévia de janela é desativada enquanto a faixa estendida ainda não foi calibrada, para evitar divergência. Fonte: https://dev.mi.com/xiaomihyperos/documentation/detail?pId=1633 .

## 1.10 — Fonte 1-bit estendida

A fonte própria 5×7 ganhou símbolos de temperatura (°C/°F), ordinais ª/º, moedas ($, €, £, ¥, ¢), ©/®/™, pontuação tipográfica, sinais matemáticos e setas. Acentos e cedilha nas letras maiúsculas são desenhados em 1-bit, inclusive texto de notificações, sem alterar a busca tolerante a acentos. A largura, altura, rasterização e limite do cache de bitmaps permanecem iguais. Emojis comuns ganham pictogramas originais 1-bit; outros usam um losango ou rosto genérico, sem depender de fontes do sistema. Pares regionais, modificadores de pele, seletores, keycaps, tags e sequências ZWJ são tratados como uma célula visual. Outros caracteres não suportados usam ponto de interrogação. Sem fontes externas, novas permissões ou trabalho de fundo.

As abas laterais Arquivos e Notas ficaram mais altas, com pictogramas de pasta e bloco desenhados em 1-bit. A área horizontal não mudou; quando o espaço é curto os pictogramas usam três pixels de largura, sem sobrepor favoritos ou relógio.
