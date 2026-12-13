precision mediump float;

varying vec2 vTexcoord;
uniform sampler2D uTexture;

uniform float smooth;
uniform float whiten;
uniform float rosy;
uniform float warm;
uniform float highlight;
uniform float brightness;
uniform float contrast;
uniform float saturation;
uniform int filterIndex;
uniform float filterAmount;
uniform float lip;
uniform float blush;
uniform float slimX;
uniform float slimY;

vec4 tap(vec2 uv) {
    return texture2D(uTexture, clamp(uv, 0.001, 0.999));
}

float luma(vec3 c) {
    return dot(c, vec3(0.2126, 0.7152, 0.0722));
}

vec3 applyFilter(vec3 c, int index, float amount) {
    vec3 target = c;
    if (index == 1) {
        // Clareador: mais luz e menos sombra amarelada.
        target = c * vec3(1.06, 1.05, 1.04) + vec3(0.03);
    } else if (index == 2) {
        // Refrescante: mais cor e contraste.
        target = (c - 0.5) * 1.08 + 0.5;
        target.r *= 0.99;
        target.b *= 1.04;
    } else if (index == 3) {
        // Tóquio: tons frios.
        target = c * vec3(0.97, 1.0, 1.06) + vec3(0.0, 0.01, 0.02);
    } else if (index == 4) {
        // Encantador: tons quentes e suaves.
        target = c * vec3(1.05, 1.01, 0.97) + vec3(0.02, 0.01, 0.0);
    } else if (index == 5) {
        // Natural: neutro, levemente dessaturado.
        target = mix(vec3(luma(c)), c, 0.94);
    }
    return mix(c, target, clamp(amount, 0.0, 1.0));
}

void main() {
    // Formato/Corpo: remapeia a UV a partir do centro.
    vec2 uv = vTexcoord;
    uv.x = (uv.x - 0.5) / max(slimX, 0.5) + 0.5;
    uv.y = (uv.y - 0.5) / max(slimY, 0.5) + 0.5;

    vec4 base = tap(uv);
    vec3 color = base.rgb;

    // Suavização da pele: média de 9 amostras + mistura com o original.
    if (smooth > 0.001) {
        vec2 stepPx = vec2(0.0018, 0.0018) * smooth;
        vec3 blur = base.rgb * 0.28;
        blur += tap(uv + vec2(stepPx.x, 0.0)).rgb * 0.09;
        blur += tap(uv - vec2(stepPx.x, 0.0)).rgb * 0.09;
        blur += tap(uv + vec2(0.0, stepPx.y)).rgb * 0.09;
        blur += tap(uv - vec2(0.0, stepPx.y)).rgb * 0.09;
        blur += tap(uv + stepPx).rgb * 0.09;
        blur += tap(uv - stepPx).rgb * 0.09;
        blur += tap(uv + vec2(stepPx.x, -stepPx.y)).rgb * 0.09;
        blur += tap(uv + vec2(-stepPx.x, stepPx.y)).rgb * 0.09;
        color = mix(base.rgb, blur, clamp(smooth, 0.0, 1.0) * 0.85);
    }

    // Cor: Filtro, brilho, contraste e saturação.
    color = applyFilter(color, filterIndex, filterAmount);

    color += brightness;
    color = (color - 0.5) * (1.0 + contrast) + 0.5;
    color = mix(vec3(luma(color)), color, 1.0 + saturation);

    // Pele: porcelana, bronze e brilho.
    color = mix(color, vec3(1.0), clamp(whiten, 0.0, 1.0) * 0.16);
    color = mix(color, color * vec3(1.08, 1.0, 0.9), clamp(warm, 0.0, 1.0));
    color = mix(color, vec3(1.0, 0.92, 0.9), clamp(rosy, 0.0, 1.0) * 0.18);
    color += vec3(0.06) * clamp(highlight, 0.0, 1.0);

    // Maquiagem: batom e blush em regiões fixas do rosto.
    float lipMask = 1.0 - smoothstep(0.0, 1.0, length((uv - vec2(0.5, 0.63)) / vec2(0.11, 0.045)));
    color = mix(color, color * vec3(1.12, 0.72, 0.75), lipMask * clamp(lip, 0.0, 1.0) * 0.75);

    float cheekL = 1.0 - smoothstep(0.0, 1.0, length((uv - vec2(0.36, 0.53)) / vec2(0.12, 0.08)));
    float cheekR = 1.0 - smoothstep(0.0, 1.0, length((uv - vec2(0.64, 0.53)) / vec2(0.12, 0.08)));
    color = mix(color, color * vec3(1.1, 0.86, 0.86), (cheekL + cheekR) * clamp(blush, 0.0, 1.0) * 0.55);

    gl_FragColor = vec4(clamp(color, 0.0, 1.0), base.a);
}
