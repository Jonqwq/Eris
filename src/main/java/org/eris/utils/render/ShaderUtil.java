package org.eris.utils.render;

import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import org.eris.utils.client.FileUtil;
import org.eris.utils.msic.MinecraftInstance;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public class ShaderUtil implements MinecraftInstance {
    private final int programID;

    public ShaderUtil(String fragmentShaderLoc, String vertexShaderLoc) {
        int program = GL20.glCreateProgram();
        try {
            int fragmentShaderID;
            switch (fragmentShaderLoc) {
                case "GaussianBlur" -> {
                    String gaussianBlur = """
                            #version 120

                            uniform sampler2D textureIn;
                            uniform vec2 texelSize, direction;
                            uniform float radius;
                            uniform float weights[256];

                            #define offset texelSize * direction

                            void main() {
                                vec3 blr = texture2D(textureIn, gl_TexCoord[0].st).rgb * weights[0];

                                for (float f = 1.0; f <= radius; f++) {
                                    blr += texture2D(textureIn, gl_TexCoord[0].st + f * offset).rgb * (weights[int(abs(f))]);
                                    blr += texture2D(textureIn, gl_TexCoord[0].st - f * offset).rgb * (weights[int(abs(f))]);
                                }

                                gl_FragColor = vec4(blr, 1.0);
                            }
                            """;
                    fragmentShaderID = createShader(new ByteArrayInputStream(gaussianBlur.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "KawaseUpBloom" -> {
                    String kawaseUpBloom = """
                            #version 120

                            uniform sampler2D inTexture, textureToCheck;
                            uniform vec2 halfpixel, offset, iResolution;
                            uniform int check;

                            void main() {
                              //  if(check && texture2D(textureToCheck, gl_TexCoord[0].st).a > 0.0) discard;
                                vec2 uv = vec2(gl_FragCoord.xy / iResolution);

                                vec4 sum = texture2D(inTexture, uv + vec2(-halfpixel.x * 2.0, 0.0) * offset);
                                sum.rgb *= sum.a;
                                vec4 smpl1 =  texture2D(inTexture, uv + vec2(-halfpixel.x, halfpixel.y) * offset);
                                smpl1.rgb *= smpl1.a;
                                sum += smpl1 * 2.0;
                                vec4 smp2 = texture2D(inTexture, uv + vec2(0.0, halfpixel.y * 2.0) * offset);
                                smp2.rgb *= smp2.a;
                                sum += smp2;
                                vec4 smp3 = texture2D(inTexture, uv + vec2(halfpixel.x, halfpixel.y) * offset);
                                smp3.rgb *= smp3.a;
                                sum += smp3 * 2.0;
                                vec4 smp4 = texture2D(inTexture, uv + vec2(halfpixel.x * 2.0, 0.0) * offset);
                                smp4.rgb *= smp4.a;
                                sum += smp4;
                                vec4 smp5 = texture2D(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);
                                smp5.rgb *= smp5.a;
                                sum += smp5 * 2.0;
                                vec4 smp6 = texture2D(inTexture, uv + vec2(0.0, -halfpixel.y * 2.0) * offset);
                                smp6.rgb *= smp6.a;
                                sum += smp6;
                                vec4 smp7 = texture2D(inTexture, uv + vec2(-halfpixel.x, -halfpixel.y) * offset);
                                smp7.rgb *= smp7.a;
                                sum += smp7 * 2.0;
                                vec4 result = sum / 12.0;
                                gl_FragColor = vec4(result.rgb / result.a, mix(result.a, result.a * (1.0 - texture2D(textureToCheck, gl_TexCoord[0].st).a),check));
                            }""";
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(kawaseUpBloom.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "KawaseDownBloom" -> {
                    String kawaseDownBloom = """
                            #version 120

                            uniform sampler2D inTexture;
                            uniform vec2 offset, halfpixel, iResolution;

                            void main() {
                                vec2 uv = vec2(gl_FragCoord.xy / iResolution);
                                vec4 sum = texture2D(inTexture, gl_TexCoord[0].st);
                                sum.rgb *= sum.a;
                                sum *= 4.0;
                                vec4 smp1 = texture2D(inTexture, uv - halfpixel.xy * offset);
                                smp1.rgb *= smp1.a;
                                sum += smp1;
                                vec4 smp2 = texture2D(inTexture, uv + halfpixel.xy * offset);
                                smp2.rgb *= smp2.a;
                                sum += smp2;
                                vec4 smp3 = texture2D(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);
                                smp3.rgb *= smp3.a;
                                sum += smp3;
                                vec4 smp4 = texture2D(inTexture, uv - vec2(halfpixel.x, -halfpixel.y) * offset);
                                smp4.rgb *= smp4.a;
                                sum += smp4;
                                vec4 result = sum / 8.0;
                                gl_FragColor = vec4(result.rgb / result.a, result.a);
                            }""";
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(kawaseDownBloom.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "KawaseUpBlur" -> {
                    String kawaseUp = """
                            #version 120

                            uniform sampler2D inTexture, textureToCheck;
                            uniform vec2 halfpixel, offset, iResolution;
                            uniform int check;

                            void main() {
                                vec2 uv = vec2(gl_FragCoord.xy / iResolution);
                                vec4 sum = texture2D(inTexture, uv + vec2(-halfpixel.x * 2.0, 0.0) * offset);
                                sum += texture2D(inTexture, uv + vec2(-halfpixel.x, halfpixel.y) * offset) * 2.0;
                                sum += texture2D(inTexture, uv + vec2(0.0, halfpixel.y * 2.0) * offset);
                                sum += texture2D(inTexture, uv + vec2(halfpixel.x, halfpixel.y) * offset) * 2.0;
                                sum += texture2D(inTexture, uv + vec2(halfpixel.x * 2.0, 0.0) * offset);
                                sum += texture2D(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset) * 2.0;
                                sum += texture2D(inTexture, uv + vec2(0.0, -halfpixel.y * 2.0) * offset);
                                sum += texture2D(inTexture, uv + vec2(-halfpixel.x, -halfpixel.y) * offset) * 2.0;

                                gl_FragColor = vec4(sum.rgb /12.0, mix(1.0, texture2D(textureToCheck, gl_TexCoord[0].st).a, check));
                            }
                            """;
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(kawaseUp.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "KawaseDownBlur" -> {
                    String kawaseDown = """
                            #version 120

                            uniform sampler2D inTexture;
                            uniform vec2 offset, halfpixel, iResolution;

                            void main() {
                                vec2 uv = vec2(gl_FragCoord.xy / iResolution);
                                vec4 sum = texture2D(inTexture, gl_TexCoord[0].st) * 4.0;
                                sum += texture2D(inTexture, uv - halfpixel.xy * offset);
                                sum += texture2D(inTexture, uv + halfpixel.xy * offset);
                                sum += texture2D(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);
                                sum += texture2D(inTexture, uv - vec2(halfpixel.x, -halfpixel.y) * offset);
                                gl_FragColor = vec4(sum.rgb * .125, 1.0);
                            }
                            """;
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(kawaseDown.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "GradientMask" -> {
                    String gradientMask = """
                            #version 120

                            uniform vec2 location, rectSize;
                            uniform sampler2D tex;
                            uniform vec3 color1, color2, color3, color4;
                            uniform float alpha;

                            #define NOISE .5/255.0

                            vec3 createGradient(vec2 coords, vec3 color1, vec3 color2, vec3 color3, vec3 color4){
                                vec3 color = mix(mix(color1.rgb, color2.rgb, coords.y), mix(color3.rgb, color4.rgb, coords.y), coords.x);
                                color += mix(NOISE, -NOISE, fract(sin(dot(coords.xy, vec2(12.9898,78.233))) * 43758.5453));
                                return color;
                            }

                            void main() {
                                vec2 coords = (gl_FragCoord.xy - location) / rectSize;
                                float texColorAlpha = texture2D(tex, gl_TexCoord[0].st).a;
                                gl_FragColor = vec4(createGradient(coords, color1, color2, color3, color4), texColorAlpha * alpha);
                            }""";
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(gradientMask.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "RoundedMask" -> {
                    String roundedMask = """
                            #version 120
                            uniform vec2 location, rectSize;
                            uniform sampler2D tex;
                            uniform float radius;
                            uniform float alpha;
                            
                            float roundSDF(vec2 p, vec2 b, float r) {
                                return length(max(abs(p) - b, 0.0)) - r;
                            }
                            
                            void main() {
                                vec2 pixelPos = gl_FragCoord.xy - location;
                                vec2 center = rectSize * 0.5;
                                float distance = roundSDF(pixelPos - center, center - radius - 1.0, radius);
                                float smoothedAlpha = 1.0 - smoothstep(0.0, 1.0, distance);
                            
                                vec4 texColor = texture2D(tex, gl_TexCoord[0].st);
                                gl_FragColor = vec4(texColor.rgb, texColor.a * smoothedAlpha * alpha);
                            }""";
                    fragmentShaderID = createShader(new ByteArrayInputStream(roundedMask.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
//                case "RoundRectOutline" -> {
//                    String roundRectOutline = """
//                            #version 120
//
//                            uniform vec2 location, rectSize;
//                            uniform vec4 color, outlineColor;
//                            uniform float radius, outlineThickness;
//
//                            float roundedSDF(vec2 centerPos, vec2 size, float radius) {
//                                return length(max(abs(centerPos) - size + radius, 0.0)) - radius;
//                            }
//
//                            void main() {
//                                float distance = roundedSDF(gl_FragCoord.xy - location - (rectSize * .5), (rectSize * .5) + (outlineThickness *.5) - 1.0, radius);
//
//                                float blendAmount = smoothstep(0., 2., abs(distance) - (outlineThickness * .5));
//
//                                vec4 insideColor = (distance < 0.) ? color : vec4(outlineColor.rgb,  0.0);
//                                gl_FragColor = mix(outlineColor, insideColor, blendAmount);
//                            }""";
//                    fragmentShaderID = this.createShader(new ByteArrayInputStream(roundRectOutline.getBytes()), GL20.GL_FRAGMENT_SHADER);
//                }
                case "RoundRectOutline" -> {
                    String roundRectOutline = """
                            #version 120
                            
                            uniform vec2 location, rectSize;
                            uniform vec4 color, outlineColor;
                            uniform float radius, outlineThickness;
                            
                            float roundedSDF(vec2 centerPos, vec2 size, float radius) {
                                return length(max(abs(centerPos) - size + radius, 0.0)) - radius;
                            }
                            
                            void main() {
                                vec2 rectHalf = rectSize * .5;
                                float distance = roundedSDF(rectHalf - (gl_TexCoord[0].st * rectSize), (rectSize * 0.5) + (outlineThickness * 0.5) - 1.0, radius);
                                float blendAmount = smoothstep(0.0, 2.0, abs(distance) - (outlineThickness * 0.5));
                            
                                vec4 insideColor = (distance < 0.0) ? color : vec4(outlineColor.rgb, 0.0);
                                gl_FragColor = mix(outlineColor, insideColor, blendAmount);
                            }""";
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(roundRectOutline.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "RoundedRect" -> {
                    String roundedRect = """
                            #version 120

                            uniform vec2 location, rectSize;
                            uniform vec4 color;
                            uniform float radius;

                            float roundSDF(vec2 p, vec2 b, float r) {
                                return length(max(abs(p) - b, 0.0)) - r;
                            }

                            void main() {
                                vec2 rectHalf = rectSize * .5;
                                float smoothedAlpha = (1.0 - smoothstep(0.0, 1.0, roundSDF(rectHalf - (gl_TexCoord[0].st * rectSize), rectHalf - radius - 1., radius))) * color.a;
                                gl_FragColor = vec4(color.rgb, smoothedAlpha);
                            }""";
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(roundedRect.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "GradientAlphaRect"  -> {
                    String roundedRect = """
                            #version 120

                            uniform vec2 rectSize;
                            uniform vec4 color;
                            uniform float gWidth;
                            uniform float startSide;

                            void main() {
                                vec2 texCoords = gl_TexCoord[0].st * rectSize;
                                float alpha;

                                if (startSide == 0) {
                                    alpha = clamp(color.a - texCoords.x / (gWidth * 3.8), 0.0, color.a);
                                } else {
                                    alpha = clamp(gl_TexCoord[0].s * color.a, 0.0, color.a);
                                }

                                gl_FragColor = vec4(color.rgb, alpha);
                            }""";
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(roundedRect.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "RoundedRectGradient" -> {
                    String roundedRectGradient = """
                            #version 120

                            uniform vec2 location, rectSize;
                            uniform vec4 color1, color2, color3, color4;
                            uniform float radius;

                            #define NOISE .5/255.0

                            float roundSDF(vec2 p, vec2 b, float r) {
                                return length(max(abs(p) - b , 0.0)) - r;
                            }

                            vec4 createGradient(vec2 coords, vec4 color1, vec4 color2, vec4 color3, vec4 color4){
                                vec4 color = mix(mix(color1, color2, coords.y), mix(color3, color4, coords.y), coords.x);
                                color += mix(NOISE, -NOISE, fract(sin(dot(coords.xy, vec2(12.9898, 78.233))) * 43758.5453));
                                return color;
                            }

                            void main() {
                                vec2 st = gl_TexCoord[0].st;
                                vec2 halfSize = rectSize * .5;

                                float smoothedAlpha =  (1.0-smoothstep(0.0, 2., roundSDF(halfSize - (gl_TexCoord[0].st * rectSize), halfSize - radius - 1., radius)));
                                vec4 gradient = createGradient(st, color1, color2, color3, color4);
                                gl_FragColor = vec4(gradient.rgb, gradient.a * smoothedAlpha);
                            }""";
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(roundedRectGradient.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "RoundedRectGradientWithAlpha" -> {
                    String roundedRectGradient = """
                            #version 120
                            
                            uniform vec2 location, rectSize;
                            uniform vec4 color1, color2, color3, color4;
                            uniform float radius;
                            
                            #define NOISE .5/255.0
                            
                            float roundSDF(vec2 p, vec2 b, float r) {
                                return length(max(abs(p) - b, 0.0)) - r;
                            }
                            
                            vec4 createGradient(vec2 coords, vec4 color1, vec4 color2, vec4 color3, vec4 color4) {
                                vec4 verticalMix1 = mix(color1, color2, coords.y);
                                vec4 verticalMix2 = mix(color3, color4, coords.y);
                                vec4 finalColor = mix(verticalMix1, verticalMix2, coords.x);
                                finalColor += mix(NOISE, -NOISE, fract(sin(dot(coords.xy, vec2(12.9898, 78.233))) * 43758.5453));
                                return finalColor;
                            }
                            
                            void main() {
                                vec2 st = gl_TexCoord[0].st;
                                vec2 halfSize = rectSize * 0.5;
                                float distance = roundSDF(halfSize - (st * rectSize), halfSize - radius - 1.0, radius);
                                float smoothedAlpha = 1.0 - smoothstep(0.0, 2.0, distance);
                                vec4 gradient = createGradient(st, color1, color2, color3, color4);
                                gl_FragColor = vec4(gradient.rgb, gradient.a * smoothedAlpha);
                            }""";
                    fragmentShaderID = this.createShader(new ByteArrayInputStream(roundedRectGradient.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "ESP" -> {
                    String esp = """
                            #version 120
                            uniform sampler2D texture;
                            uniform sampler2D texture2;
                            uniform vec2 texelSize;
                            uniform vec2 direction;
                            uniform float alpha;
                            uniform vec3 color;
                            uniform int radius;

                            float gaussian(float x, float sigma) {
                                float power_2 = x / sigma;
                                return (1.0 / (sigma * 2.50662827463)) * exp(-0.5 * (power_2 * power_2));
                            }

                            void main() {
                                vec2 texCoord = gl_TexCoord[0].st;

                                if (direction.y == 1)
                                    if (texture2D(texture2, texCoord).a != 0.0) return;

                                vec4 blurred_color = vec4(0.0);

                                for (float r = -radius; r <= radius; r++) {
                                    blurred_color += texture2D(texture, texCoord + r * texelSize * direction) * gaussian(r, radius / 2);
                                }

                                if (blurred_color.a > 0) {
                                    if (direction.x == 0) {
                                        gl_FragColor = vec4(color.rgb / 255.0, blurred_color.a * alpha);
                                    } else {
                                        gl_FragColor = vec4(color.rgb / 255.0, blurred_color.a);
                                    }
                                }
                            }""";
                    fragmentShaderID = createShader(new ByteArrayInputStream(esp.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "Circle" -> {
                    String circle = """
                            #version 120

                            #define PI 3.14159265359

                            uniform float radialSmoothness, radius, borderThickness, progress;
                            uniform int change;
                            uniform vec4 color;
                            uniform vec2 pos;

                            void main() {
                                vec2 st = gl_FragCoord.xy - (pos + radius + borderThickness);

                                float circle = sqrt(dot(st,st));

                                float smoothedAlpha = 1.0 - smoothstep(borderThickness, borderThickness + borderThickness, abs(radius-circle));
                                vec4 circleColor = vec4(color.rgb, smoothedAlpha * color.a);

                                gl_FragColor = mix(vec4(circleColor.rgb, 0.0), circleColor, smoothstep(- PI / 3, radialSmoothness, change * (atan(st.y, st.x) + PI / 4 - (progress - 0.5) * PI * 2.5)));
                            }
                            """;
                    fragmentShaderID = createShader(new ByteArrayInputStream(circle.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                case "RoundedRectColorBar" -> {
                    String multiVerticalGradient = """
                            #version 120
                            
                            uniform vec2 location, rectSize;
                            uniform int totalBlocks;
                            uniform float radius;
                            
                            vec3 hsb2rgb(float h, float s, float b) {
                                vec3 c = vec3(h, s, b);
                                vec3 rgb = clamp(abs(mod(c.x*6.0 + vec3(0.0, 4.0, 2.0), 6.0) - 3.0) - 1.0, 0.0, 1.0);
                                rgb = rgb * rgb * (3.0 - 2.0 * rgb);
                                return c.z * mix(vec3(1.0), rgb, c.y);
                            }
                            
                            float roundSDF(vec2 p, vec2 b, float r) {
                                return length(max(abs(p) - b, 0.0)) - r;
                            }
                            
                            void main() {
                                vec2 st = gl_TexCoord[0].st;
                            
                                float blockIndex = floor(st.y * float(totalBlocks));
                                float localY = fract(st.y * float(totalBlocks));
                                float topHue = blockIndex / float(totalBlocks);
                                float bottomHue = (blockIndex + 1.0) / float(totalBlocks);
                            
                                vec3 topRGB = hsb2rgb(topHue, 1.0, 1.0);
                                vec3 bottomRGB = hsb2rgb(bottomHue, 1.0, 1.0);
                                vec3 finalColor = mix(topRGB, bottomRGB, localY);
                            
                                vec2 pixelPos = st * rectSize;
                                vec2 center = rectSize * 0.5;
                                float distance = roundSDF(pixelPos - center, center - radius - 1.0, radius);
                                float smoothedAlpha = 1.0 - smoothstep(0.0, 2.0, distance);
                            
                                gl_FragColor = vec4(finalColor, smoothedAlpha);
                            }""";
                    fragmentShaderID = createShader(new ByteArrayInputStream(multiVerticalGradient.getBytes()), GL20.GL_FRAGMENT_SHADER);
                }
                default -> fragmentShaderID = this.createShader(mc.getResourceManager().getResource(new ResourceLocation(fragmentShaderLoc)).getInputStream(), GL20.GL_FRAGMENT_SHADER);
            }
            GL20.glAttachShader(program, fragmentShaderID);
            int vertexShaderID = this.createShader(mc.getResourceManager().getResource(new ResourceLocation(vertexShaderLoc)).getInputStream(), 35633);
            GL20.glAttachShader(program, vertexShaderID);
        } catch (IOException exception) {
            // Empty catch block
        }
        GL20.glLinkProgram(program);
        int status = GL20.glGetProgrami(program, GL20.GL_LINK_STATUS);
        if (status == 0) {
            throw new IllegalStateException("Shader failed to link!");
        }
        this.programID = program;
    }

    public ShaderUtil(String fragmentShaderLoc) {
        this(fragmentShaderLoc, "client/shader/vertex.vsh");
    }

    public void setUniformi(String name, int... args) {
        int loc = GL20.glGetUniformLocation(this.programID, name);
        if (args.length > 1) {
            GL20.glUniform2i(loc, args[0], args[1]);
        } else {
            GL20.glUniform1i(loc, args[0]);
        }
    }

    public int getUniform(String name) {
        return GL20.glGetUniformLocation(programID, name);
    }

    public static void drawQuads(float x, float y, float width, float height) {
        GL11.glBegin(7);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(x, y + height);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(x + width, y + height);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(x + width, y);
        GL11.glEnd();
    }

    public static void drawQuads() {
        ScaledResolution sr = new ScaledResolution(mc);
        float width = (float) sr.getScaledWidth_double();
        float height = (float) sr.getScaledHeight_double();
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0f, 1.0f);
        GL11.glVertex2f(0.0f, 0.0f);
        GL11.glTexCoord2f(0.0f, 0.0f);
        GL11.glVertex2f(0.0f, height);
        GL11.glTexCoord2f(1.0f, 0.0f);
        GL11.glVertex2f(width, height);
        GL11.glTexCoord2f(1.0f, 1.0f);
        GL11.glVertex2f(width, 0.0f);
        GL11.glEnd();
    }

    public static void drawParallelogram(float x, float y, float offset, float width, float height) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0, 0);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0, 1);
        GL11.glVertex2f(x + offset, y + height);
        GL11.glTexCoord2f(1, 1);
        GL11.glVertex2f(x + width + offset, y + height);
        GL11.glTexCoord2f(1, 0);
        GL11.glVertex2f(x + width, y);
        GL11.glEnd();
    }

    public static void drawTrapezoid(float x, float y, float offset, float width, float height) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0, 0);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0, 1);
        GL11.glVertex2f(x + offset, y + height);
        GL11.glTexCoord2f(1, 1);
        GL11.glVertex2f(x + width, y + height);
        GL11.glTexCoord2f(1, 0);
        GL11.glVertex2f(x + width + offset, y);
        GL11.glEnd();
    }

    public static void drawRightTrapezoid(float x, float y, float offset, float width, float height, boolean down) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0, 0);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0, 1);
        GL11.glVertex2f(x, y + height);
        GL11.glTexCoord2f(1, 1);
        GL11.glVertex2f(x + width + (down ? offset : 0), y + height);
        GL11.glTexCoord2f(1, 0);
        GL11.glVertex2f(x + width + (down ? 0 : offset), y);
        GL11.glEnd();
    }

    public void setUniformf(String name, float... args) {
        int loc = GL20.glGetUniformLocation(this.programID, name);
        switch (args.length) {
            case 1 -> GL20.glUniform1f(loc, args[0]);
            case 2 -> GL20.glUniform2f(loc, args[0], args[1]);
            case 3 -> GL20.glUniform3f(loc, args[0], args[1], args[2]);
            case 4 -> GL20.glUniform4f(loc, args[0], args[1], args[2], args[3]);
        }
    }

    private int createShader(InputStream inputStream, int shaderType) {
        int shader = GL20.glCreateShader(shaderType);
        GL20.glShaderSource(shader, FileUtil.readInputStream(inputStream));
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, 35713) == 0) {
            System.out.println(GL20.glGetShaderInfoLog(shader, 4096));
            throw new IllegalStateException(String.format("Shader (%s) failed to compile!", shaderType));
        }
        return shader;
    }

    public void init() {
        GL20.glUseProgram(this.programID);
    }

    public void unload() {
        GL20.glUseProgram(0);
    }
}
