#version 150

uniform sampler2D DiffuseSampler;

in vec2 texCoord;
in vec2 oneTexel;

uniform vec2 InSize;
uniform float ColorReveal;
uniform float WaveRadius;
uniform float WaveCenterX;
uniform float WaveCenterY;
uniform float WaveR;
uniform float WaveG;
uniform float WaveB;
uniform float EdgeStrength;

out vec4 fragColor;

float luma(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

void main() {
    vec4 centerCol = texture(DiffuseSampler, texCoord);

    // 4-neighbor Sobel-like edge detection for crisp white block/entity outlines
    vec3 left  = texture(DiffuseSampler, texCoord - vec2(oneTexel.x, 0.0)).rgb;
    vec3 right = texture(DiffuseSampler, texCoord + vec2(oneTexel.x, 0.0)).rgb;
    vec3 up    = texture(DiffuseSampler, texCoord + vec2(0.0, oneTexel.y)).rgb;
    vec3 down  = texture(DiffuseSampler, texCoord - vec2(0.0, oneTexel.y)).rgb;

    vec3 diffX = abs(right - left);
    vec3 diffY = abs(up - down);
    float edgeRgb = length(diffX) + length(diffY);
    float edgeLuma = abs(luma(right) - luma(left)) + abs(luma(up) - luma(down));
    float edge = smoothstep(0.075, 0.22, (edgeRgb * 0.65 + edgeLuma * 0.55) * EdgeStrength);

    // Silent base: pitch black world with crisp glowing white outlines
    vec3 silentWorld = vec3(0.008, 0.008, 0.014) + vec3(0.92, 0.96, 1.0) * edge;

    // Aspect-corrected distance from the sound wave center on screen
    float aspect = InSize.x / max(InSize.y, 1.0);
    vec2 delta = texCoord - vec2(WaveCenterX, WaveCenterY);
    delta.x *= aspect;
    float dist = length(delta);

    // Color returns inside the expanding soundwave and smoothly fades as ColorReveal drops
    float insideWave = 1.0 - smoothstep(WaveRadius - 0.12, WaveRadius + 0.02, dist);
    float revealAmount = clamp(insideWave * ColorReveal * 1.15, 0.0, 1.0);

    // Glowing wavefront ring at the edge of the soundwave
    vec3 waveColor = vec3(WaveR, WaveG, WaveB);
    float ringBand = 1.0 - smoothstep(0.0, 0.055, abs(dist - WaveRadius));
    float ringVisible = ringBand * clamp(ColorReveal * 1.3, 0.0, 1.0);
    vec3 ringGlow = waveColor * ringVisible * (0.45 + 0.95 * edge);

    vec3 finalRgb = mix(silentWorld, centerCol.rgb, revealAmount) + ringGlow;
    fragColor = vec4(finalRgb, 1.0);
}
