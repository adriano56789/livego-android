const fs = require('fs');
const p = 'app/src/main/java/com/livego/app/ui/screens/ChatScreen.kt';
let data = fs.readFileSync(p, 'utf8');
const crlf = data.includes('\r\n');
let lf = data.replace(/\r\n/g, '\n');
const oldBlock = `    // Composer aberto = teclado + barra de input acima dele. Fechado = barra
    // "Diga oi..." FIXA no rodapé (nunca sobe nem desce).
    var composerOpen by remember { mutableStateOf(false) }
    // Teclado: com adjustResize a janela encolhe e o compositor já fica acima do
    // IME (keyboardOffset = 0). Em devices que ignoram adjustResize, o hook
    // devolve a altura real e o offset manual entra como fallback.
    val imePx by rememberKeyboardInset()
    val imeHeight = with(LocalDensity.current) { imePx.toDp() }
    val keyboardOffset by animateDpAsState(
        targetValue = if (composerOpen) imeHeight else 0.dp,
        animationSpec = tween(250),
        label = "privateChatKeyboardOffset",
    )
    // Teclado recolhido pelo sistema → volta para a barra fixa.
    var imeWasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(imePx, composerOpen) {
        if (imePx > 0) {
            imeWasVisible = true
        } else if (composerOpen && imeWasVisible) {
            composerOpen = false
            imeWasVisible = false
        }
        if (!composerOpen) imeWasVisible = false
    }
`;
if (!lf.includes(oldBlock)) {
  console.error('OLD BLOCK NOT FOUND');
  process.exit(1);
}
const newBlock = `    // Composer aberto = teclado + barra de input acima dele. Fechado = barra
    // "Diga oi..." FIXA no rodapé (nunca sobe nem desce).
    var composerOpen by remember { mutableStateOf(false) }
    // Altura efetiva do teclado: 0 quando o sistema redimensiona a janela
    // (adjustResize) e a altura real do IME quando o aparelho não redimensiona.
    // Antes ficava em 0.dp em aparelhos sem resize e a barra ficava atrás do
    // teclado.
    val imePx by rememberKeyboardInset()
    val imeHeight = with(LocalDensity.current) { imePx.toDp() }
    val keyboardOffset by animateDpAsState(
        targetValue = if (composerOpen) imeHeight else 0.dp,
        animationSpec = tween(250),
        label = "privateChatKeyboardOffset",
    )
    // Fonte confiável de "teclado aberto". Com adjustResize o WindowInsets.ime
    // pode ficar 0 mesmo com o teclado visível; por isso usamos rememberImeVisible
    // (que olha a altura real) e não o imePx para decidir fechar/abrir.
    val imeVisible by rememberImeVisible()
    var imeWasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(imeVisible, composerOpen) {
        if (imeVisible) {
            imeWasVisible = true
        } else if (composerOpen && imeWasVisible) {
            // O teclado foi recolhido pelo sistema de verdade -> volta à barra fixa.
            composerOpen = false
            imeWasVisible = false
        }
        if (!composerOpen) imeWasVisible = false
    }
`;
lf = lf.replace(oldBlock, newBlock);
fs.writeFileSync(p, crlf ? lf.replace(/\n/g, '\r\n') : lf);
console.log('ok');
