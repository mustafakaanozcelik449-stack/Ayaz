package com.example.game.render3d

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.util.Log
import androidx.compose.ui.graphics.Color
import com.example.game.data.CreatureEntity
import com.example.game.data.EggFryEntity
import com.example.game.data.HabitatEntity
import com.example.game.data.SandboxTileEntity
import com.example.game.engine.ActivePanel
import com.example.game.engine.ParticlePool
import com.example.game.engine.WorldUiState
import com.example.game.model.ActiveTool
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.CosmicAndNationCatalog
import com.example.game.model.CourierPhase
import com.example.game.model.DynamicWeatherType
import com.example.game.model.EmpireAndAdventureCatalog
import com.example.game.model.GraphicsPreset
import com.example.game.model.HabitatType
import com.example.game.model.MegaContentCatalog
import com.example.game.model.MythicCompanionDef
import com.example.game.model.SpeciesCatalog
import com.example.game.model.ThiefPhase
import com.example.game.model.TurkeyClock
import com.example.game.model.TurkeySeason
import com.example.game.model.VehicleType
import com.example.game.model.WorldRelicKind
import com.example.game.model.WorldZone
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class World3DRenderer(private val context: Context) : GLSurfaceView.Renderer {

    @Volatile
    var latestState: WorldUiState = WorldUiState()

    var stateProvider: (() -> WorldUiState)? = null
    var particlePool: ParticlePool? = null

    private val textures = TextureLibrary(context)

    private var program = 0
    private var aPosLoc = -1
    private var aNormLoc = -1
    private var aTexLoc = -1
    private var aColorLoc = -1
    private var aMatLoc = -1

    private var uMvpLoc = -1
    private var uModelLoc = -1
    private var uTexLoc = -1
    private var uColorTintLoc = -1
    private var uMatOverrideLoc = -1
    private var uTimeLoc = -1
    private var uSunDirLoc = -1
    private var uFogColorLoc = -1
    private var uCamPosLoc = -1
    private var uNightFactorLoc = -1
    private var uRainWetnessLoc = -1

    private lateinit var unitCube: PrimitiveMesh
    private lateinit var unitSphere: PrimitiveMesh
    private lateinit var unitSphereLow: PrimitiveMesh
    private lateinit var unitCylinder: PrimitiveMesh
    private lateinit var unitCylinderLow: PrimitiveMesh
    private lateinit var unitCone: PrimitiveMesh
    private lateinit var unitWedge: PrimitiveMesh
    private lateinit var unitCapsule: PrimitiveMesh
    private lateinit var unitTorso: PrimitiveMesh
    private lateinit var unitFishBody: PrimitiveMesh
    private lateinit var unitDiscusBody: PrimitiveMesh
    private lateinit var unitSharkMesh: PrimitiveMesh
    private lateinit var unitMantaMesh: PrimitiveMesh
    private lateinit var unitSeahorseMesh: PrimitiveMesh
    private lateinit var unitSnailShell: PrimitiveMesh
    private lateinit var unitShrimpBody: PrimitiveMesh
    private lateinit var unitSweptFin: PrimitiveMesh
    private lateinit var unitBirdBody: PrimitiveMesh
    private lateinit var unitBirdHead: PrimitiveMesh
    private lateinit var unitBirdTalons: PrimitiveMesh
    private lateinit var unitBirdWing: PrimitiveMesh
    private lateinit var unitTailFin: PrimitiveMesh
    private lateinit var unitFlowingFin: PrimitiveMesh
    private lateinit var unitHookBeak: PrimitiveMesh
    private lateinit var unitToucanBill: PrimitiveMesh
    private lateinit var unitDragonBody: PrimitiveMesh
    private lateinit var unitCrystalJelly: PrimitiveMesh
    private lateinit var unitLeafCluster: PrimitiveMesh
    private lateinit var unitHumanHead: PrimitiveMesh
    private lateinit var unitHairCap: PrimitiveMesh
    private lateinit var unitLimb: PrimitiveMesh
    private lateinit var unitHand: PrimitiveMesh
    private lateinit var unitShoe: PrimitiveMesh
    private lateinit var unitCarChassis: PrimitiveMesh
    private lateinit var unitSportChassis: PrimitiveMesh
    private lateinit var unitSuvChassis: PrimitiveMesh
    private lateinit var unitPickupBody: PrimitiveMesh
    private lateinit var unitVanBody: PrimitiveMesh
    private lateinit var unitTruckCab: PrimitiveMesh
    private lateinit var unitCarCabin: PrimitiveMesh
    private lateinit var unitTreadedTire: PrimitiveMesh
    private lateinit var unitAlloyRim: PrimitiveMesh
    private lateinit var unitMotoFrame: PrimitiveMesh
    private lateinit var unitBoatHull: PrimitiveMesh
    private lateinit var unitCurvedSail: PrimitiveMesh
    private lateinit var unitSupersonicJet: PrimitiveMesh
    private lateinit var unitJetCanopy: PrimitiveMesh
    private lateinit var unitPropPlaneAirframe: PrimitiveMesh
    private lateinit var unitTwistedProp: PrimitiveMesh
    private lateinit var unitHeliFuselage: PrimitiveMesh
    private lateinit var unitSteeringWheel: PrimitiveMesh
    private lateinit var unitPlaneFuselage: PrimitiveMesh
    private lateinit var unitAeroWing: PrimitiveMesh
    private lateinit var unitCageWiresRegular: PrimitiveMesh
    private lateinit var unitCageWiresAviary: PrimitiveMesh
    private lateinit var unitRainCluster: PrimitiveMesh
    private lateinit var unitSnowCluster: PrimitiveMesh
    private lateinit var skyDome: PrimitiveMesh

    private var staticChunks: List<StaticWorldChunk> = emptyList()
    private var staticGlassMesh: PrimitiveMesh? = null
    private var builtShopTheme = ""
    private var builtCityId = ""
    private var builtSeason: TurkeySeason? = null

    private val projMatrix = FloatArray(16)
    private var surfaceAspect = 1.77f
    private var currentFov = 58f
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val identityMatrix = FloatArray(16).apply { Matrix.setIdentityM(this, 0) }

    // Pre-allocated small hierarchical transform stack (zero GC allocations per frame)
    private val matStack = Array(8) { FloatArray(16) }
    private var stackTop = 0

    // Smooth runtime animation state per creature ID
    private data class CreatureAnimState(
        var headingDeg: Float = 0f,
        var smoothZ: Float = 0f,
        var bankDeg: Float = 0f,
        var initialized: Boolean = false
    )
    private val animStates = HashMap<Long, CreatureAnimState>(64)

    // GPU VBO + GL state caches (zero per-frame FloatBuffer attribute re-streaming)
    private val vboScratch = IntArray(1)
    private val activeVboIds = ArrayList<Int>(48)
    private var boundVboId = -1
    private var attribsEnabled = false
    private var cachedTintR = -1f
    private var cachedTintG = -1f
    private var cachedTintB = -1f
    private var cachedTintA = -1f
    private var cachedMatOverride = -99f

    // Pre-allocated per-frame lookup buckets (eliminates groupBy/split GC churn)
    private val creaturesByHab = HashMap<Long, MutableList<CreatureEntity>>(32)
    private val eggsByHab = HashMap<Long, MutableList<EggFryEntity>>(16)
    private val plantIdCache = HashMap<String, List<String>>(32)
    private val sunPosScratch = FloatArray(3)
    private var cachedCityId = ""
    private var cachedCityDef = CityAndChainCatalog.cityById("MERKEZ")
    private var cachedCityBranches: List<com.example.game.model.ChainBranchDef> = emptyList()
    private var cachedCityRelics: List<com.example.game.model.WorldRelicDef> = emptyList()
    private var cachedBranchRelicCityId = ""
    private var cachedChainBranchesRef: List<com.example.game.model.ChainBranchState> = emptyList()
    private val ownedBranchesById = HashMap<String, com.example.game.model.ChainBranchState>(8)
    private var cachedHabsRef: List<HabitatEntity> = emptyList()
    private var cachedAquaticHabs: List<HabitatEntity> = emptyList()
    private var habBoundMinX = -20f
    private var habBoundMaxX = 50f
    private var habBoundMinZ = -24f
    private var habBoundMaxZ = 14f
    private val visibleChunks = ArrayList<StaticWorldChunk>(36)
    private val texSlots = TexSlot.entries

    // Adaptive GPU/CPU auto-scaler driven by EWMA real frame render work
    var onAdaptiveResScaleChanged: ((Float) -> Unit)? = null
    private var ewmaRenderMs = 12f
    private var adaptiveQuality = 1.0f
    private var adaptiveResMul = 1.0f
    private var slowFrameStreak = 0
    private var fastFrameStreak = 0
    private var onlineTexCheckCounter = 0

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        boundVboId = -1
        attribsEnabled = false
        cachedTintR = -1f
        cachedTintG = -1f
        cachedTintB = -1f
        cachedTintA = -1f
        cachedMatOverride = -99f
        activeVboIds.clear()

        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)

        val vs = """
            attribute vec3 aPos;
            attribute vec3 aNorm;
            attribute vec2 aTex;
            attribute vec3 aColor;
            attribute float aMat;

            uniform mat4 uMVP;
            uniform mat4 uModel;
            uniform float uTime;

            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec2 vTex;
            varying vec3 vColor;
            varying float vMat;

            void main() {
                vec4 wp = uModel * vec4(aPos, 1.0);
                vec4 clipPos = uMVP * vec4(aPos, 1.0);
                // Shader foliage wind sway (MatId.FOLIAGE == 8.0)
                if (aMat > 7.5 && aMat < 8.5) {
                    float wFactor = clamp(aPos.y + 0.15, 0.0, 1.4);
                    float gust = sin(uTime * 2.3 + wp.x * 1.15 + wp.z * 0.95) * 0.042 * wFactor;
                    wp.x += gust;
                    wp.z += gust * 0.65;
                    clipPos.x += gust * 0.35;
                } else if (aMat > 0.5 && aMat < 1.5) {
                    float wave = sin(wp.x * 1.1 + uTime * 2.2) * cos(wp.z * 1.1 - uTime * 1.7) * 0.024;
                    wp.y += wave;
                    clipPos.y += wave * 0.45;
                }
                vWorldPos = wp.xyz;
                vNormal = (uModel * vec4(aNorm, 0.0)).xyz;
                vTex = aTex;
                vColor = aColor;
                vMat = aMat;
                gl_Position = clipPos;
            }
        """.trimIndent()

        val fs = """
            precision mediump float;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            varying vec2 vTex;
            varying vec3 vColor;
            varying float vMat;

            uniform sampler2D uTex;
            uniform vec4 uColorTint;
            uniform float uMatOverride;
            uniform float uTime;
            uniform vec3 uSunDir;
            uniform vec3 uFogColor;
            uniform vec3 uCamPos;
            uniform float uNightFactor;
            uniform float uRainWetness;

            void main() {
                vec4 texSample = texture2D(uTex, vTex);
                vec3 baseCol = texSample.rgb * vColor * uColorTint.rgb;
                float matId = (uMatOverride >= 0.0) ? uMatOverride : vMat;

                vec3 toCam = uCamPos - vWorldPos;
                float camLen = length(toCam);

                // Fast-path early exit for emissive geometry (sky dome, stars, clouds, beacons, particles, signage)
                if (matId > 1.5 && matId < 2.5) {
                    vec3 eLit = mix(baseCol * 1.08, baseCol * 1.38, uNightFactor);
                    float fogE = clamp((camLen - 55.0) / 165.0, 0.0, 0.85) * 0.28;
                    gl_FragColor = vec4(mix(eLit, uFogColor, fogE), uColorTint.a);
                    return;
                }

                vec3 n = normalize(vNormal + vec3(0.0, 0.0001, 0.0));
                vec3 viewDir = (camLen > 0.0001) ? (toCam / camLen) : vec3(0.0, 0.0, 1.0);
                float ndv = max(dot(n, viewDir), 0.0);

                float specStrength = 0.06;
                float waterFres = 0.0;
                float organicSss = 0.0;
                if (matId > 9.5) {
                    // SKIN_ORGANIC: warm subsurface scatter wrap + subtle organic satin sheen
                    organicSss = 1.0;
                    specStrength = 0.18;
                } else if (matId > 8.5) {
                    // CLEARCOAT: automotive metallic lacquer & aerospace paint Fresnel reflection
                    float omC = 1.0 - ndv;
                    float coatFres = omC * omC * omC;
                    vec3 skyReflC = mix(uFogColor * 1.10, vec3(0.72, 0.86, 1.0), (n.y * 0.5 + 0.5) * (1.0 - uNightFactor));
                    baseCol = mix(baseCol, skyReflC, coatFres * 0.42);
                    specStrength = 0.88;
                } else if (matId > 7.5) {
                    specStrength = 0.10;
                } else if (matId > 5.5) {
                    specStrength = 0.02;
                } else if (matId > 4.5) {
                    specStrength = 0.16;
                } else if (matId > 3.5) {
                    specStrength = 0.34;
                } else if (matId > 2.5) {
                    specStrength = 0.78;
                } else if (matId > 0.5) {
                    float w1 = sin(vWorldPos.x * 2.4 + uTime * 2.2) * cos(vWorldPos.z * 2.2 - uTime * 1.8);
                    float w2 = cos(vWorldPos.x * 1.5 - uTime * 1.6) * sin(vWorldPos.z * 2.9 + uTime * 2.1);
                    float caustic = sin(vWorldPos.x * 3.8 + uTime * 2.5) * cos(vWorldPos.z * 3.6 - uTime * 2.1) * 0.5 + 0.5;
                    n = normalize(n + vec3(w1 * 0.10, 0.0, w2 * 0.10));
                    baseCol += vec3(0.05, 0.14, 0.16) * (w1 * 0.5 + 0.5) + vec3(0.03, 0.07, 0.08) * caustic;
                    float omW = 1.0 - max(dot(n, viewDir), 0.0);
                    waterFres = omW * omW * omW;
                    vec3 skyRefl = mix(uFogColor * 1.14, vec3(0.46, 0.78, 0.98), 0.32 * (1.0 - uNightFactor));
                    baseCol = mix(baseCol, skyRefl, waterFres * 0.65);
                    specStrength = 0.92;
                }

                float ndl = max(dot(n, uSunDir), 0.0);
                float wrapNdl = max((dot(n, uSunDir) + 0.22 + organicSss * 0.16) / (1.22 + organicSss * 0.16), 0.0);
                float hemi = n.y * 0.24 + 0.76;
                float golden = clamp(1.0 - uSunDir.y * 2.1, 0.0, 1.0) * (1.0 - uNightFactor);
                vec3 skyGroundFill = mix(vec3(0.84, 0.78, 0.70), mix(vec3(0.95, 0.98, 1.05), vec3(1.05, 0.88, 0.72), golden * 0.5), n.y * 0.5 + 0.5);
                if (organicSss > 0.5) {
                    float backScatter = clamp(1.0 - abs(dot(n, uSunDir)), 0.0, 1.0) * (1.0 - ndv);
                    baseCol += vec3(0.07, 0.035, 0.025) * backScatter;
                }
                float rim = 0.0;
                if (camLen < 48.0) {
                    float om = 1.0 - ndv;
                    rim = om * om * (0.14 + golden * 0.10 + organicSss * 0.10);
                }

                // Bounding-guarded indoor check: skips 20 step() ops for outdoor/sky/pier pixels
                float indoor = 0.0;
                float mainIndoor = 0.0;
                float vetIndoor = 0.0;
                float policeIndoor = 0.0;
                float galeriIndoor = 0.0;
                if (vWorldPos.z <= 2.20 && vWorldPos.y <= 7.90) {
                    if (vWorldPos.x >= -10.15 && vWorldPos.x <= 14.15 && vWorldPos.z <= 2.05) {
                        mainIndoor = 1.0;
                        indoor = 1.0;
                    } else if (vWorldPos.z >= -7.65 && vWorldPos.y <= 4.25) {
                        if (vWorldPos.x >= 34.85 && vWorldPos.x <= 46.15 && vWorldPos.y <= 4.10) {
                            vetIndoor = 1.0;
                            indoor = 1.0;
                        } else if (vWorldPos.x >= -48.15 && vWorldPos.x <= -36.35 && vWorldPos.y <= 4.12) {
                            policeIndoor = 1.0;
                            indoor = 1.0;
                        } else if (vWorldPos.x >= 56.35 && vWorldPos.x <= 68.65 && vWorldPos.z <= 2.18) {
                            galeriIndoor = 1.0;
                            indoor = 1.0;
                        }
                    }
                }

                float sunVis = mix(1.0, 0.42, indoor);
                float baseAmb = mix(mix(0.56, 0.34, uNightFactor), mix(0.50, 0.32, uNightFactor), indoor) * hemi;
                float diffuse = mix(ndl, wrapNdl, 0.35) * mix(0.56, 0.25, uNightFactor) * sunVis;

                // Rain wetness puddle reflections on outdoor upward-facing surfaces
                if (uRainWetness > 0.04 && indoor < 0.5 && n.y > 0.72 && (matId < 0.5 || matId > 1.5)) {
                    float pNoise = sin(vWorldPos.x * 0.45) * cos(vWorldPos.z * 0.45) + sin(vWorldPos.x * 1.15 - vWorldPos.z * 0.95) * 0.45;
                    float puddle = smoothstep(0.22, 0.78, pNoise) * uRainWetness;
                    baseCol *= mix(1.0, 0.76, puddle * 0.85);
                    specStrength = max(specStrength, puddle * 0.78);
                    float fresWet = (1.0 - ndv) * (1.0 - ndv);
                    baseCol = mix(baseCol, uFogColor * 1.08, puddle * fresWet * 0.42);
                }

                float floorRelY = (vWorldPos.y > 3.90) ? max(vWorldPos.y - 4.13, 0.0) : max(vWorldPos.y, 0.0);
                float groundAo = mix(0.84, 1.0, clamp(floorRelY * 1.6, 0.0, 1.0));

                float extraLight = 0.0;
                vec3 lightCol = vec3(1.0, 0.92, 0.78);
                if (indoor > 0.5) {
                    if (mainIndoor > 0.5) {
                        if (vWorldPos.y < 3.90) {
                            vec3 dL1 = vec3(3.8, 2.85, -5.0) - vWorldPos;
                            vec3 dL2 = vec3(10.2, 2.85, -5.0) - vWorldPos;
                            vec3 dL3 = vec3(7.0, 2.85, -1.8) - vWorldPos;
                            vec3 dL4 = vec3(-5.0, 3.35, -4.0) - vWorldPos;
                            extraLight = (1.0 / (1.0 + 0.14 * dot(dL1, dL1))
                                + 1.0 / (1.0 + 0.14 * dot(dL2, dL2))
                                + 1.0 / (1.0 + 0.16 * dot(dL3, dL3))
                                + 1.0 / (1.0 + 0.12 * dot(dL4, dL4))) * 0.50;
                        } else {
                            vec3 dL5 = vec3(-5.5, 6.65, -4.8) - vWorldPos;
                            vec3 dL6 = vec3(6.8, 6.65, -4.8) - vWorldPos;
                            extraLight = (1.0 / (1.0 + 0.11 * dot(dL5, dL5))
                                + 1.0 / (1.0 + 0.11 * dot(dL6, dL6))) * 0.50;
                        }
                    } else if (vetIndoor > 0.5) {
                        vec3 dL7 = vec3(40.5, 3.05, -3.5) - vWorldPos;
                        extraLight = (1.0 / (1.0 + 0.10 * dot(dL7, dL7))) * 0.50;
                    } else if (policeIndoor > 0.5) {
                        vec3 dL8 = vec3(-42.0, 3.05, -3.5) - vWorldPos;
                        extraLight = (1.0 / (1.0 + 0.10 * dot(dL8, dL8))) * 0.50;
                    } else {
                        vec3 dL9 = vec3(62.5, 3.15, -3.5) - vWorldPos;
                        extraLight = (1.0 / (1.0 + 0.09 * dot(dL9, dL9))) * 0.50;
                    }
                } else if (uNightFactor > 0.02 && abs(vWorldPos.x - 13.0) < 34.0 && abs(vWorldPos.z - 4.67) < 22.0 && vWorldPos.y < 8.5) {
                    vec3 dS1 = vec3(-6.0, 2.95, 4.67) - vWorldPos;
                    vec3 dS2 = vec3(6.5, 2.95, 4.67) - vWorldPos;
                    vec3 dS3 = vec3(18.0, 2.95, 4.67) - vWorldPos;
                    vec3 dS4 = vec3(32.5, 2.95, 4.67) - vWorldPos;
                    extraLight = (1.0 / (1.0 + 0.06 * dot(dS1, dS1))
                        + 1.0 / (1.0 + 0.06 * dot(dS2, dS2))
                        + 1.0 / (1.0 + 0.06 * dot(dS3, dS3))
                        + 1.0 / (1.0 + 0.06 * dot(dS4, dS4))) * (0.16 + 0.82 * uNightFactor);
                    lightCol = vec3(1.0, 0.84, 0.56);
                }

                float spec = 0.0;
                if (specStrength > 0.0 && ndl > 0.0 && camLen < 56.0) {
                    vec3 halfVec = normalize(uSunDir + viewDir);
                    float ndh = max(dot(n, halfVec), 0.0);
                    float s2 = ndh * ndh;
                    float s4 = s2 * s2;
                    float s8 = s4 * s4;
                    float isSharpSpec = ((matId > 0.5 && matId < 4.5) || (matId > 8.5 && matId < 9.5)) ? 1.0 : 0.0;
                    float sTerm = mix(s8, s8 * s8 * s4, isSharpSpec);
                    spec = sTerm * specStrength * mix(1.0, 0.55, uNightFactor);
                }

                vec3 specCol = (matId > 0.5 && matId < 1.5)
                    ? mix(vec3(1.0, 0.96, 0.84), vec3(0.76, 0.88, 1.0), uNightFactor)
                    : mix(vec3(1.0, 0.97, 0.90), vec3(1.0, 0.86, 0.65), golden * 0.55);
                vec3 lit = baseCol * skyGroundFill * groundAo * (vec3(baseAmb + diffuse + rim) + lightCol * extraLight) + specCol * spec;
                // Filmic tone curve for crisp highlights and rich shader contrast
                lit = (lit * (2.25 * lit + vec3(0.04))) / (lit * (2.15 * lit + vec3(0.62)) + vec3(0.16));

                float fog = clamp((camLen - 52.0) / 145.0, 0.0, 0.92);
                vec3 finalCol = mix(lit, uFogColor, fog);
                float outAlpha = uColorTint.a;
                if (matId > 2.5 && matId < 3.5) {
                    float f1 = max(1.0 - abs(dot(n, viewDir)), 0.0);
                    outAlpha = clamp(uColorTint.a + f1 * f1 * 0.24, 0.12, 0.65);
                }
                gl_FragColor = vec4(finalCol, outAlpha);
            }
        """.trimIndent()

        program = linkProgram(vs, fs)
        if (program == 0) {
            Log.e(TAG, "Primary shader failed, activating ultra-safe fallback shader")
            val fallbackVs = """
                attribute vec3 aPos;
                attribute vec3 aNorm;
                attribute vec2 aTex;
                attribute vec3 aColor;
                attribute float aMat;
                uniform mat4 uMVP;
                varying vec3 vColor;
                varying vec2 vTex;
                void main() {
                    vColor = aColor;
                    vTex = aTex;
                    gl_Position = uMVP * vec4(aPos, 1.0);
                }
            """.trimIndent()
            val fallbackFs = """
                precision mediump float;
                uniform sampler2D uTex;
                uniform vec4 uColorTint;
                varying vec3 vColor;
                varying vec2 vTex;
                void main() {
                    vec4 tx = texture2D(uTex, vTex);
                    gl_FragColor = vec4(tx.rgb * vColor * uColorTint.rgb, uColorTint.a);
                }
            """.trimIndent()
            program = linkProgram(fallbackVs, fallbackFs)
        }

        aPosLoc = GLES20.glGetAttribLocation(program, "aPos")
        aNormLoc = GLES20.glGetAttribLocation(program, "aNorm")
        aTexLoc = GLES20.glGetAttribLocation(program, "aTex")
        aColorLoc = GLES20.glGetAttribLocation(program, "aColor")
        aMatLoc = GLES20.glGetAttribLocation(program, "aMat")

        uMvpLoc = GLES20.glGetUniformLocation(program, "uMVP")
        uModelLoc = GLES20.glGetUniformLocation(program, "uModel")
        uTexLoc = GLES20.glGetUniformLocation(program, "uTex")
        uColorTintLoc = GLES20.glGetUniformLocation(program, "uColorTint")
        uMatOverrideLoc = GLES20.glGetUniformLocation(program, "uMatOverride")
        uTimeLoc = GLES20.glGetUniformLocation(program, "uTime")
        uSunDirLoc = GLES20.glGetUniformLocation(program, "uSunDir")
        uFogColorLoc = GLES20.glGetUniformLocation(program, "uFogColor")
        uCamPosLoc = GLES20.glGetUniformLocation(program, "uCamPos")
        uNightFactorLoc = GLES20.glGetUniformLocation(program, "uNightFactor")
        uRainWetnessLoc = GLES20.glGetUniformLocation(program, "uRainWetness")

        textures.loadAll()

        unitCube = World3DMeshBuilder.buildUnitCube()
        unitSphere = World3DMeshBuilder.buildUnitSphere(8, 10)
        unitSphereLow = World3DMeshBuilder.buildUnitSphere(6, 8)
        unitCylinder = World3DMeshBuilder.buildUnitCylinder(10)
        unitCylinderLow = World3DMeshBuilder.buildUnitCylinder(8)
        unitCone = World3DMeshBuilder.buildUnitCone(10)
        unitWedge = World3DMeshBuilder.buildUnitWedge()
        unitCapsule = World3DMeshBuilder.buildUnitCapsule(5, 8)
        unitTorso = World3DMeshBuilder.buildUnitTaperedTorso()
        unitFishBody = World3DMeshBuilder.buildUnitFishBody(18, 18)
        unitDiscusBody = World3DOrganicMeshes.buildDiscusAngelfishBody(16, 18)
        unitSharkMesh = World3DOrganicMeshes.buildSculptedSharkMesh(18, 16)
        unitMantaMesh = World3DOrganicMeshes.buildSculptedMantaMesh()
        unitSeahorseMesh = World3DOrganicMeshes.buildSculptedSeahorseMesh()
        unitSnailShell = World3DOrganicMeshes.buildSculptedSnailShell()
        unitShrimpBody = World3DOrganicMeshes.buildSculptedShrimpBody()
        unitSweptFin = World3DOrganicMeshes.buildSweptFin()
        unitBirdBody = World3DMeshBuilder.buildUnitBirdBody(14, 16)
        unitBirdHead = World3DOrganicMeshes.buildSculptedBirdHead(12, 16)
        unitBirdTalons = World3DOrganicMeshes.buildBirdTalons()
        unitBirdWing = World3DMeshBuilder.buildUnitBirdWing()
        unitTailFin = World3DMeshBuilder.buildUnitTailFin()
        unitFlowingFin = World3DMeshBuilder.buildUnitFlowingFin(12)
        unitHookBeak = World3DMeshBuilder.buildUnitHookBeak()
        unitToucanBill = World3DOrganicMeshes.buildToucanBill()
        unitDragonBody = World3DOrganicMeshes.buildDragonBodyMesh()
        unitCrystalJelly = World3DOrganicMeshes.buildCrystalJellyMesh()
        unitLeafCluster = World3DMeshBuilder.buildUnitLeafCluster(5)
        unitHumanHead = World3DMeshBuilder.buildUnitHumanHead(16, 24)
        unitHairCap = World3DMeshBuilder.buildUnitHairCap(10, 20)
        unitLimb = World3DMeshBuilder.buildUnitLimb(6, 10)
        unitHand = World3DMeshBuilder.buildUnitHand()
        unitShoe = World3DMeshBuilder.buildUnitShoe()
        unitCarChassis = World3DMeshBuilder.buildUnitCarChassis()
        unitSportChassis = World3DVehicleMeshes.buildDetailedCarChassis(isSport = true)
        unitSuvChassis = World3DVehicleMeshes.buildDetailedSuvChassis()
        unitPickupBody = World3DVehicleMeshes.buildDetailedPickupBody()
        unitVanBody = World3DVehicleMeshes.buildDetailedVanBody()
        unitTruckCab = World3DVehicleMeshes.buildDetailedTruckCab()
        unitCarCabin = World3DMeshBuilder.buildUnitCarCabin()
        unitTreadedTire = World3DVehicleMeshes.buildTreadedTire(20)
        unitAlloyRim = World3DVehicleMeshes.buildMultiSpokeAlloyRim()
        unitMotoFrame = World3DVehicleMeshes.buildSculptedMotoFrame()
        unitBoatHull = World3DMeshBuilder.buildUnitBoatHull()
        unitCurvedSail = World3DVehicleMeshes.buildCurvedSail()
        unitSupersonicJet = World3DVehicleMeshes.buildSupersonicJetAirframe()
        unitJetCanopy = World3DVehicleMeshes.buildJetBubbleCanopy(10, 14)
        unitPropPlaneAirframe = World3DVehicleMeshes.buildPropPlaneAirframe()
        unitTwistedProp = World3DVehicleMeshes.buildTwistedPropeller()
        unitHeliFuselage = World3DVehicleMeshes.buildSculptedHeliFuselage()
        unitSteeringWheel = World3DVehicleMeshes.buildSteeringWheelTorus(18, 8)
        unitPlaneFuselage = World3DMeshBuilder.buildUnitPlaneFuselage()
        unitAeroWing = World3DMeshBuilder.buildUnitAeroWing()
        unitCageWiresRegular = World3DMeshBuilder.buildCageWireframe(isAviary = false)
        unitCageWiresAviary = World3DMeshBuilder.buildCageWireframe(isAviary = true)
        unitRainCluster = World3DMeshBuilder.buildRainClusterMesh()
        unitSnowCluster = World3DMeshBuilder.buildSnowClusterMesh()
        skyDome = World3DMeshBuilder.buildSkyDome(16)

        val initInfo = TurkeyClock.snapshot()
        staticChunks = World3DMeshBuilder.buildChunkedStaticWorld(
            shopThemeId = latestState.player.shopThemeId,
            cityId = latestState.player.currentCityId,
            season = initInfo.season
        )
        builtShopTheme = latestState.player.shopThemeId
        builtCityId = latestState.player.currentCityId
        builtSeason = initInfo.season
        staticGlassMesh = World3DMeshBuilder.buildStaticGlassBuffer()

        // Upload all unit primitives + static world chunks to GPU VBOs once
        uploadPrimitiveVbos()
        for (chunk in staticChunks) {
            for (mesh in chunk.batches.values) ensureMeshVbo(mesh)
        }
        staticGlassMesh?.let { ensureMeshVbo(it) }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        surfaceAspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, currentFov, surfaceAspect, 0.22f, 240f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val frameStartNs = System.nanoTime()
        val state = stateProvider?.invoke() ?: latestState
        val perf = state.perfSettings
        val preset = perf.graphicsPreset
        val drawScale = (perf.drawDistanceMul * preset.drawDistScale * (0.72f + 0.28f * adaptiveQuality)).coerceIn(0.45f, 1.65f)
        val detailSqScale = preset.detailDistSqScale * (0.55f + 0.45f * adaptiveQuality)
        val weather = state.dynamicWeather
        val stormLightning = if (weather == DynamicWeatherType.STORM) {
            val cycle = state.simTimeSec % 9.2f
            if (cycle < 0.14f || cycle in 0.24f..0.32f) 0.34f else 0f
        } else 0f
        val skyBrightMul = (weather.skyDarken + stormLightning).coerceIn(0.45f, 1.25f)

        val modalOpen = state.activePanel != ActivePanel.NONE
        textures.resetBindCache()
        if ((onlineTexCheckCounter++ % 30) == 0) {
            textures.checkOnlineTextureUpdates()
        }
        boundVboId = -1
        attribsEnabled = false
        cachedTintR = -1f
        cachedMatOverride = -99f

        val nowMs = System.currentTimeMillis()
        val turkeyInfo = TurkeyClock.cachedSnapshot(nowMs)
        val tod = state.player.timeOfDay
        val isNight = TurkeyClock.isNight(tod, turkeyInfo.sunriseHour, turkeyInfo.sunsetHour)
        val isSunset = TurkeyClock.isTwilight(tod, turkeyInfo.sunriseHour, turkeyInfo.sunsetHour)
        val nightFactor = (if (isNight) 1f else if (isSunset) 0.45f else 0f).coerceAtLeast(if (weather == DynamicWeatherType.STORM) 0.28f else 0f)
        val cityDef = if (state.player.currentCityId == cachedCityId) {
            cachedCityDef
        } else {
            CityAndChainCatalog.cityById(state.player.currentCityId).also {
                cachedCityId = state.player.currentCityId
                cachedCityDef = it
            }
        }

        val skyR = ((if (isNight) 0.06f else if (isSunset) 0.92f else 0.55f) * cityDef.skyTintR * skyBrightMul).coerceIn(0f, 1f)
        val skyG = ((if (isNight) 0.11f else if (isSunset) 0.58f else 0.82f) * cityDef.skyTintG * skyBrightMul).coerceIn(0f, 1f)
        val skyB = ((if (isNight) 0.18f else if (isSunset) 0.42f else 0.94f) * cityDef.skyTintB * skyBrightMul).coerceIn(0f, 1f)
        val fogMix = weather.fogDensity.coerceIn(0f, 0.72f)
        val fogTarget = if (isNight) 0.22f else 0.76f
        val fogR = (skyR * (1f - fogMix) + fogTarget * fogMix).coerceIn(0f, 1f)
        val fogG = (skyG * (1f - fogMix) + fogTarget * fogMix).coerceIn(0f, 1f)
        val fogB = (skyB * (1f - fogMix) + (fogTarget + 0.04f) * fogMix).coerceIn(0f, 1f)
        GLES20.glClearColor(fogR, fogG, fogB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        if (program == 0) return

        if (builtShopTheme != state.player.shopThemeId ||
            builtCityId != state.player.currentCityId ||
            builtSeason != turkeyInfo.season
        ) {
            deleteChunkVbos(staticChunks)
            staticChunks = World3DMeshBuilder.buildChunkedStaticWorld(
                shopThemeId = state.player.shopThemeId,
                cityId = state.player.currentCityId,
                season = turkeyInfo.season
            )
            builtShopTheme = state.player.shopThemeId
            builtCityId = state.player.currentCityId
            builtSeason = turkeyInfo.season
            for (chunk in staticChunks) {
                for (mesh in chunk.batches.values) ensureMeshVbo(mesh)
            }
        }

        val activeCutscene = state.activeCutscene
        val activeVehicle = state.player.activeVehicle
        val isMounted = activeVehicle != VehicleType.NONE && activeCutscene == null
        val isThirdPersonVehicle = isMounted && !state.vehicleCockpitView

        val speedNormFov = if (isMounted) {
            (abs(state.vehicleSpeedMps) / 28f).coerceIn(0f, 1f)
        } else 0f
        val targetFov = if (activeCutscene != null) 54f else 58f + speedNormFov * 7.5f
        if (abs(targetFov - currentFov) > 0.05f) {
            currentFov += (targetFov - currentFov) * 0.14f
            Matrix.perspectiveM(projMatrix, 0, currentFov, surfaceAspect, 0.22f, 240f)
        }

        val camX: Float
        val camY: Float
        val camZ: Float
        val lookX: Float
        val lookY: Float
        val lookZ: Float
        val rightX: Float
        val rightZ: Float
        if (activeCutscene != null) {
            val pose = com.example.game.model.CutsceneCatalog.evaluateCameraPose(activeCutscene.def, activeCutscene.elapsedSec)
            camX = pose.camX
            camY = pose.camY
            camZ = pose.camZ
            val cyRad = Math.toRadians(pose.yawDeg.toDouble())
            val cpRad = Math.toRadians(pose.pitchDeg.toDouble())
            lookX = (sin(cyRad) * cos(cpRad)).toFloat()
            lookY = sin(cpRad).toFloat()
            lookZ = (-cos(cyRad) * cos(cpRad)).toFloat()
            rightX = cos(cyRad).toFloat()
            rightZ = sin(cyRad).toFloat()
            Matrix.setLookAtM(
                viewMatrix, 0,
                camX, camY, camZ,
                camX + lookX, camY + lookY, camZ + lookZ,
                0f, 1f, 0f
            )
        } else {
            val yawRad = Math.toRadians(state.yawDeg.toDouble())
            val shakeAmt = state.cameraShake.coerceIn(0f, 0.65f)
            val shakePitch = if (shakeAmt > 0.005f) sin(state.simTimeSec * 46f) * shakeAmt * 8f else 0f
            val stumbleRoll = if (state.stumbleTimerSec > 0f) sin(state.simTimeSec * 28f) * 7.5f * state.stumbleTimerSec else 0f
            val effectivePitchDeg = (state.pitchDeg + shakePitch + (if (isMounted) state.vehiclePitchDeg * 0.48f else 0f)).coerceIn(-48f, 48f)
            val pitchRad = Math.toRadians(effectivePitchDeg.toDouble())
            lookX = (sin(yawRad) * cos(pitchRad)).toFloat()
            lookY = sin(pitchRad).toFloat()
            lookZ = (-cos(yawRad) * cos(pitchRad)).toFloat()

            rightX = cos(yawRad).toFloat()
            rightZ = sin(yawRad).toFloat()
            val rollRad = Math.toRadians(((if (isMounted) state.vehicleRollDeg * 0.55f else 0f) + stumbleRoll).toDouble())
            val sinRoll = sin(rollRad).toFloat()
            val camUpX = rightX * sinRoll
            val camUpY = cos(rollRad).toFloat()
            val camUpZ = rightZ * sinRoll

            if (isThirdPersonVehicle) {
                val backDist = when {
                    activeVehicle.isAircraft || activeVehicle.styleTag == "TRUCK" ||
                        activeVehicle.styleTag == "CARGO_SHIP" || activeVehicle.styleTag == "YACHT" -> 8.8f
                    activeVehicle.styleTag == "SAILBOAT" -> 7.2f
                    activeVehicle.styleTag == "BOAT" -> 6.6f
                    activeVehicle.styleTag in TWO_WHEEL_STYLES -> 5.0f
                    else -> 6.4f
                } + speedNormFov * 1.15f
                val upDist = when {
                    activeVehicle.isAircraft || activeVehicle.styleTag == "CARGO_SHIP" || activeVehicle.styleTag == "YACHT" -> 3.3f
                    activeVehicle.styleTag == "TRUCK" -> 2.9f
                    else -> 2.4f
                }
                val targetY = state.playerFloorY + state.walkBobY * 0.45f + (if (activeVehicle.isAircraft) 1.0f else 1.15f)
                val chaseSteerOffset = state.vehicleSteerNorm * 0.42f
                camX = state.playerX - lookX * backDist - rightX * chaseSteerOffset
                camZ = state.playerZ - lookZ * backDist - rightZ * chaseSteerOffset
                camY = (state.playerFloorY + state.walkBobY * 0.65f + upDist - lookY * 2.2f).coerceAtLeast(state.playerFloorY + 0.9f)
                Matrix.setLookAtM(
                    viewMatrix, 0,
                    camX, camY, camZ,
                    state.playerX + lookX * 3.0f, targetY + lookY * 2.0f, state.playerZ + lookZ * 3.0f,
                    camUpX, camUpY, camUpZ
                )
            } else {
                val joltX = if (shakeAmt > 0.005f) cos(state.simTimeSec * 52f) * shakeAmt * 0.14f else 0f
                val joltY = if (shakeAmt > 0.005f) sin(state.simTimeSec * 38f) * shakeAmt * 0.12f else 0f
                camX = state.playerX + rightX * state.walkSwayX + joltX
                camY = state.playerY + state.walkBobY + joltY
                camZ = state.playerZ + rightZ * state.walkSwayX
                Matrix.setLookAtM(
                    viewMatrix, 0,
                    camX, camY, camZ,
                    camX + lookX, camY + lookY, camZ + lookZ,
                    camUpX, camUpY, camUpZ
                )
            }
        }
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        TurkeyClock.sunWorldPositionInto(sunPosScratch, tod, turkeyInfo.dayOfYear, turkeyInfo.season)
        val sunX = sunPosScratch[0]
        val sunY = sunPosScratch[1]
        val sunZ = sunPosScratch[2]
        val sunLen = sqrt(sunX * sunX + sunY * sunY + sunZ * sunZ).coerceAtLeast(1f)
        val rainWetness = when (weather) {
            DynamicWeatherType.STORM -> 1.0f
            DynamicWeatherType.RAIN -> 0.82f
            DynamicWeatherType.SNOW -> 0.30f
            else -> 0.0f
        }

        GLES20.glUseProgram(program)
        if (uTexLoc >= 0) GLES20.glUniform1i(uTexLoc, 0)
        if (uTimeLoc >= 0) GLES20.glUniform1f(uTimeLoc, state.simTimeSec)
        if (uSunDirLoc >= 0) GLES20.glUniform3f(uSunDirLoc, sunX / sunLen, sunY / sunLen, sunZ / sunLen)
        if (uFogColorLoc >= 0) GLES20.glUniform3f(uFogColorLoc, fogR, fogG, fogB)
        if (uCamPosLoc >= 0) GLES20.glUniform3f(uCamPosLoc, camX, camY, camZ)
        if (uNightFactorLoc >= 0) GLES20.glUniform1f(uNightFactorLoc, nightFactor)
        if (uRainWetnessLoc >= 0) GLES20.glUniform1f(uRainWetnessLoc, rainWetness)

        // ============================================================
        // PASS 1: OPAQUE TEXTURED 3D WORLD (SPATIALLY CHUNK-CULLED!)
        // ============================================================
        textures.bind(TexSlot.WHITE)
        drawSkyBodyAndClouds(
            camX = camX,
            camZ = camZ,
            lookX = lookX,
            lookZ = lookZ,
            time = state.simTimeSec,
            isNight = isNight,
            isSunset = isSunset,
            sunX = sunX,
            sunY = sunY,
            sunZ = sunZ,
            skyTintR = cityDef.skyTintR * skyBrightMul,
            skyTintG = cityDef.skyTintG * skyBrightMul,
            skyTintB = cityDef.skyTintB * skyBrightMul
        )

        if (uModelLoc >= 0) GLES20.glUniformMatrix4fv(uModelLoc, 1, false, identityMatrix, 0)
        if (uMvpLoc >= 0) GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, vpMatrix, 0)
        setTintAndMat(1f, 1f, 1f, 1f, -1f)

        val chunkMaxDist = 92f * drawScale
        visibleChunks.clear()
        for (ci in staticChunks.indices) {
            val chunk = staticChunks[ci]
            if (isVisible(chunk.cx, chunk.cz, chunk.radius, camX, camZ, lookX, lookZ, chunkMaxDist)) {
                visibleChunks.add(chunk)
            }
        }
        // Texture-slot outer batching eliminates ~45 redundant glBindTexture switches per frame
        for (slotIdx in texSlots.indices) {
            val slot = texSlots[slotIdx]
            var slotBound = false
            for (vi in visibleChunks.indices) {
                val mesh = visibleChunks[vi].batches[slot]
                if (mesh != null && mesh.vertexCount > 0) {
                    if (!slotBound) {
                        textures.bind(slot)
                        slotBound = true
                    }
                    drawMesh(mesh)
                }
            }
        }

        val indoorFarSkip = !isMounted && (
            state.activeZone == WorldZone.ROOM ||
                state.activeZone == WorldZone.UPSTAIRS ||
                (state.activeZone == WorldZone.SHOP && camZ < -1.8f && lookZ < 0.35f)
            )

        if (!indoorFarSkip) {
            drawOpenOceanAndCityBeacons(camX, camZ, lookX, lookZ, cityDef, state.simTimeSec)
        }

        // Interactive Shop Open/Close Sign
        if (isVisible(4.2f, 1.82f, 1.5f, camX, camZ, lookX, lookZ, 44f)) {
            val signColor = if (state.player.shopOpen) COL_SIGN_OPEN else COL_SIGN_CLOSED
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCube, 4.2f, 1.95f, 1.82f, 0.85f, 0.44f, 0.08f, signColor, mat = MatId.EMISSIVE)
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCube, 4.2f, 1.95f, 1.82f, 0.92f, 0.50f, 0.05f, COL_SIGN_FRAME, mat = MatId.WOOD)
        }

        // Security Alarm LED indicator above storefront when installed
        if (state.player.hasSecurityAlarm && isVisible(8.5f, 1.82f, 1.0f, camX, camZ, lookX, lookZ, 30f)) {
            textures.bind(TexSlot.WHITE)
            val pulse = if (state.activeThief != null) {
                if ((state.simTimeSec * 8f).toInt() % 2 == 0) COL_ALARM_RED else COL_ALARM_DARK
            } else COL_ALARM_OK
            drawPrimitive(unitCube, 8.5f, 2.52f, 1.82f, 0.18f, 0.12f, 0.10f, COL_DARK_SLATE)
            drawPrimitive(unitSphere, 8.5f, 2.52f, 1.88f, 0.08f, 0.08f, 0.06f, pulse, mat = MatId.EMISSIVE)
        }

        // 2nd Floor Interactive Apartment Props (Smart TV Console + Panoramic West-Wall Aquarium)
        if ((camY > 2.4f || state.activeZone.name == "UPSTAIRS") && isVisible(-6.8f, -3.5f, 7.5f, camX, camZ, lookX, lookZ, 30f)) {
            drawUpstairsInteractiveLoftDecor3D(state.upstairsTvChannel, state.simTimeSec)
        }

        // Interactive Wholesale Delivery Crate beside counter when packages await unboxing
        if (state.pendingCrateRewards > 0 && isVisible(4.5f, -2.0f, 1.4f, camX, camZ, lookX, lookZ, 26f)) {
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCube, 4.5f, 0.30f, -2.0f, 0.68f, 0.56f, 0.54f, COL_CRATE_WOOD, mat = MatId.WOOD)
            drawPrimitive(unitCube, 4.5f, 0.59f, -2.0f, 0.72f, 0.06f, 0.58f, COL_CRATE_LID, mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCube, 4.5f, 0.31f, -1.72f, 0.24f, 0.18f, 0.02f, COL_CREAM_LABEL)
            drawPrimitive(unitCube, 4.30f, 0.31f, -2.0f, 0.05f, 0.58f, 0.57f, COL_CRATE_STRAP)
            drawPrimitive(unitCube, 4.70f, 0.31f, -2.0f, 0.05f, 0.58f, 0.57f, COL_CRATE_STRAP)
            val markerY = 0.88f + sin(state.simTimeSec * 4.2f) * 0.06f
            drawPrimitive(unitCube, 4.5f, markerY, -2.0f, 0.16f, 0.16f, 0.16f, COL_AMBER_GLOW, rotY = state.simTimeSec * 65f, mat = MatId.EMISSIVE)
        }

        // Physical Unboxed Cargo Crates waiting inside shop (aim & tap to unpack!)
        for ((cIdx, crate) in state.unboxedCrates.withIndex()) {
            if (!isVisible(crate.worldX, crate.worldZ, 1.2f, camX, camZ, lookX, lookZ, 24f)) continue
            val isAnimal = crate.payloadKind.name == "CREATURE" || crate.payloadKind.name == "PAIR"
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCube, crate.worldX, 0.27f, crate.worldZ, 0.58f, 0.52f, 0.52f, if (isAnimal) COL_CRATE_ANIMAL else COL_CRATE_SUPPLY, mat = MatId.WOOD)
            drawPrimitive(unitCube, crate.worldX, 0.55f, crate.worldZ, 0.62f, 0.06f, 0.56f, COL_CRATE_ANIMAL_LID, mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCube, crate.worldX, 0.28f, crate.worldZ + 0.265f, 0.24f, 0.16f, 0.02f, COL_CREAM_LABEL)
            drawPrimitive(unitCube, crate.worldX, 0.28f, crate.worldZ, 0.10f, 0.54f, 0.54f, COL_CRATE_RIBBON)
            if (isAnimal) {
                drawPrimitive(unitCube, crate.worldX, 0.42f, crate.worldZ + 0.265f, 0.40f, 0.06f, 0.02f, COL_DARK_SLATE)
            }
            val beaconCol = if (crate.needsCourierCode) COL_CRATE_CODE else COL_ALARM_OK
            val markerY = 0.80f + sin(state.simTimeSec * 4.5f + cIdx) * 0.055f
            drawPrimitive(unitCube, crate.worldX, markerY, crate.worldZ, 0.15f, 0.15f, 0.15f, beaconCol, rotY = state.simTimeSec * 70f + cIdx * 35f, mat = MatId.EMISSIVE)
        }

        // Oto & Motor Galerisi Showroom Vehicles + Player's Parked Outdoor Vehicle
        if (isVisible(55.2f, -2.5f, 2.0f, camX, camZ, lookX, lookZ, 34f)) {
            drawVehicle3D(VehicleType.ELECTRIC_BIKE, 55.2f, 0.14f, -2.5f, yawDeg = 28f, time = state.simTimeSec, highDetail = isWithinDistSq(55.2f, -2.5f, camX, camZ, 225f))
        }
        if (isVisible(58.4f, -2.5f, 2.2f, camX, camZ, lookX, lookZ, 34f)) {
            drawVehicle3D(VehicleType.MOTORCYCLE, 58.4f, 0.14f, -2.5f, yawDeg = 18f, time = state.simTimeSec, highDetail = isWithinDistSq(58.4f, -2.5f, camX, camZ, 225f))
        }
        if (isVisible(66.6f, -2.5f, 3.0f, camX, camZ, lookX, lookZ, 34f)) {
            drawVehicle3D(VehicleType.CARGO_CAR, 66.6f, 0.14f, -2.5f, yawDeg = -18f, time = state.simTimeSec, highDetail = isWithinDistSq(66.6f, -2.5f, camX, camZ, 225f))
        }
        if (isVisible(70.0f, -2.5f, 2.8f, camX, camZ, lookX, lookZ, 34f)) {
            drawVehicle3D(VehicleType.SPORTS_GT, 70.0f, 0.14f, -2.5f, yawDeg = -28f, time = state.simTimeSec, highDetail = isWithinDistSq(70.0f, -2.5f, camX, camZ, 225f))
        }
        if (isVisible(55.6f, 4.1f, 2.2f, camX, camZ, lookX, lookZ, 34f)) {
            drawVehicle3D(VehicleType.HYPERCAR_APEX, 55.6f, 0.0f, 4.1f, yawDeg = 36f, time = state.simTimeSec, highDetail = isWithinDistSq(55.6f, 4.1f, camX, camZ, 225f))
        }
        if (isVisible(69.5f, 4.1f, 3.0f, camX, camZ, lookX, lookZ, 34f)) {
            drawVehicle3D(VehicleType.EURO_TIR_SEMI, 69.5f, 0.0f, 4.1f, yawDeg = -34f, time = state.simTimeSec, highDetail = isWithinDistSq(69.5f, 4.1f, camX, camZ, 225f))
        }
        if (state.player.activeVehicle == VehicleType.NONE && state.player.parkedVehicleType != VehicleType.NONE) {
            val pvx = state.player.parkedVehicleX
            val pvz = state.player.parkedVehicleZ
            if (isVisible(pvx, pvz, 4.5f, camX, camZ, lookX, lookZ, 64f * drawScale)) {
                val onSea = pvz >= 13.8f || pvx < -280f || pvx > 330f || pvz < -275f
                val pvY = if (state.player.parkedVehicleType.isWatercraft && !state.player.parkedVehicleType.isAircraft && onSea) {
                    -0.18f + sin(state.simTimeSec * 1.9f) * 0.04f * weather.waveAmpMul
                } else 0f
                val neonCol = EmpireAndAdventureCatalog.neonColorForId(state.activeNeonColorId)
                drawVehicle3D(
                    type = state.player.parkedVehicleType,
                    x = pvx,
                    y = pvY,
                    z = pvz,
                    yawDeg = 90f,
                    time = state.simTimeSec,
                    highDetail = isWithinDistSq(pvx, pvz, camX, camZ, 324f * detailSqScale),
                    neonColor = neonCol
                )
            }
        }
        if (isThirdPersonVehicle) {
            val onSea = state.playerZ >= 13.8f || state.playerX < -280f || state.playerX > 330f || state.playerZ < -275f
            val rideY = if (activeVehicle.isWatercraft && !activeVehicle.isAircraft && onSea) {
                state.playerFloorY - 0.16f + sin(state.simTimeSec * 2.1f) * 0.035f * weather.waveAmpMul
            } else state.playerFloorY
            val weatherRoll = if (activeVehicle.isWatercraft && !activeVehicle.isAircraft && onSea) {
                sin(state.simTimeSec * 1.6f) * 1.8f * (weather.waveAmpMul - 0.7f).coerceAtLeast(0f)
            } else 0f
            val neonCol = EmpireAndAdventureCatalog.neonColorForId(state.activeNeonColorId)
            drawVehicle3D(
                type = activeVehicle,
                x = state.playerX,
                y = rideY + state.walkBobY * 0.4f,
                z = state.playerZ,
                yawDeg = 180f - state.yawDeg,
                time = state.simTimeSec,
                highDetail = true,
                pitchDeg = state.vehiclePitchDeg,
                rollDeg = -state.vehicleRollDeg + weatherRoll,
                wheelSpinDeg = state.wheelSpinDeg,
                steerNormDeg = state.vehicleSteerNorm * 26f,
                speedRatio = speedNormFov,
                neonColor = neonCol
            )
        }

        if (!indoorFarSkip) {
            // Parked Police Patrol Car outside Polis Karakolu (-38.0, 8.6)
            if (isVisible(-38.0f, 8.6f, 2.6f, camX, camZ, lookX, lookZ, 38f * drawScale)) {
                drawPoliceCruiser3D(x = -38.0f, z = 8.6f, time = state.simTimeSec, yawDeg = 90f)
            }

            // Active Cruising Police Patrol Car looping along South Boulevard
            val patrolSpeed = if (state.activeThief != null) 10.5f else 6.8f
            val patrolSpan = 160f // -65 .. +95
            val patrolMod = (state.simTimeSec * patrolSpeed) % (patrolSpan * 2f)
            val patrolEast = patrolMod < patrolSpan
            val patrolX = if (patrolEast) (-65f + patrolMod) else (95f - (patrolMod - patrolSpan))
            val patrolZ = if (patrolEast) 9.2f else 6.6f
            val patrolYaw = if (patrolEast) 90f else -90f
            if (isVisible(patrolX, patrolZ, 3.0f, camX, camZ, lookX, lookZ, 56f * drawScale)) {
                drawPoliceCruiser3D(x = patrolX, z = patrolZ, time = state.simTimeSec, yawDeg = patrolYaw)
            }

            // Live Cycling 3D Boulevard Traffic Lights
            for (tl in com.example.game.engine.WorldExpansionEngine.boulevardTrafficLights) {
                if (isVisible(tl.x, tl.z, 4.5f, camX, camZ, lookX, lookZ, 68f * drawScale)) {
                    drawTrafficLight3D(tl.x, tl.z, tl.phaseOffsetSec, state.simTimeSec)
                }
            }

            // Open-Sea Coral Reefs & Dive Buoy Spots
            for ((spotIdx, spot) in com.example.game.engine.WorldExpansionEngine.coralDiveSpots.withIndex()) {
                if (isVisible(spot.first, spot.second, 6.5f, camX, camZ, lookX, lookZ, 84f * drawScale)) {
                    drawCoralReefSpot3D(spot.first, spot.second, state.simTimeSec, weather.waveAmpMul, spotIdx)
                }
            }

            // City Bank & Jewelry Vault (-32.0, -2.2), Trade Port (49.5, 12.2), Airport Helipad (-32.5, 12.0)
            if (isVisible(-32.0f, -2.2f, 5.5f, camX, camZ, lookX, lookZ, 64f * drawScale)) {
                drawBankVaultLandmark3D(-32.0f, -2.2f, state.simTimeSec)
            }
            if (isVisible(49.5f, 13.5f, 8.0f, camX, camZ, lookX, lookZ, 76f * drawScale)) {
                drawTradePortLandmark3D(49.5f, 12.2f, state.simTimeSec, weather.waveAmpMul)
            }
            if (isVisible(-32.5f, 12.0f, 7.5f, camX, camZ, lookX, lookZ, 76f * drawScale)) {
                drawHelipadLandmark3D(-32.5f, 12.0f, state.simTimeSec)
            }

            // International Airport Sky Departure Gate (-116, 10, -57) & Terminal Boarding Beacon (-112, -57)
            if (isVisible(-114f, -57f, 10f, camX, camZ, lookX, lookZ, 115f * drawScale)) {
                drawSkyDepartureGate3D(-116.0f, 10.0f, -57.0f, state.simTimeSec)
                drawAirportBoardingMarker3D(-112.0f, -57.0f, state.simTimeSec)
            }
        }

        // Presidential Palace / White House Dynamic Guards & Governed Beacon (X=82, Z=-150)
        if (!indoorFarSkip && isVisible(82f, -155f, 18f, camX, camZ, lookX, lookZ, 95f * drawScale)) {
            drawPalaceDynamics3D(state, camX, camZ, detailSqScale)
        }

        // Golden Wedding Garden & Iso Wedding Raid Scene (X=-61.5, Z=-223)
        if (!indoorFarSkip && isVisible(-61.5f, -223f, 22f, camX, camZ, lookX, lookZ, 92f * drawScale)) {
            drawWeddingScene3D(state, camX, camZ, detailSqScale)
        }

        // Inter-World Cosmic Stargate & Spaceport (X=135, Z=25)
        if (!indoorFarSkip && isVisible(135f, 25f, 14f, camX, camZ, lookX, lookZ, 98f * drawScale)) {
            drawInterworldPortal3D(state, camX, camZ)
        }

        // Moon Base Crystals & Bio-Dome Lights (X=195, Z=85)
        if (!indoorFarSkip && isVisible(195f, 85f, 32f, camX, camZ, lookX, lookZ, 118f * drawScale)) {
            drawMoonBaseDynamics3D(state, camX, camZ)
        }

        // Pirate Treasure Island Chests & Lanterns (X=85, Z=195)
        if (!indoorFarSkip && isVisible(85f, 195f, 26f, camX, camZ, lookX, lookZ, 118f * drawScale)) {
            drawTreasureIslandDynamics3D(state, camX, camZ)
        }

        // Aqua Zoo Marine Park Swimming Sharks & Rays (X=-125, Z=28)
        if (!indoorFarSkip && isVisible(-125f, 28f, 28f, camX, camZ, lookX, lookZ, 105f * drawScale)) {
            drawAquaZooDynamics3D(state, camX, camZ, detailSqScale)
        }

        // Waterfront Luxury Villa Upgrades (X=-72, Z=28)
        if (!indoorFarSkip && isVisible(-72f, 28f, 24f, camX, camZ, lookX, lookZ, 96f * drawScale)) {
            drawLuxuryVillaDynamics3D(state, camX, camZ)
        }

        // Player Empire Custom Billboards
        if (!indoorFarSkip && state.ownedBillboards.isNotEmpty()) {
            drawEmpireBillboards3D(state, camX, camZ, lookX, lookZ, drawScale)
        }

        // Active 3D Mythic Companion Pet flying beside player
        state.activeCompanion?.let { comp ->
            drawActiveCompanion3D(
                comp = comp,
                camX = camX,
                camY = camY,
                camZ = camZ,
                lookX = lookX,
                lookZ = lookZ,
                rightX = rightX,
                rightZ = rightZ,
                yawDeg = state.yawDeg,
                time = state.simTimeSec,
                isThirdPerson = isThirdPersonVehicle,
                playerX = state.playerX,
                playerY = state.playerFloorY + 1.5f,
                playerZ = state.playerZ
            )
        }

        // Walk-In Chain Market Branches & 20 Relics in the active city (O(1) cached per city!)
        val activeCityId = state.player.currentCityId
        if (cachedBranchRelicCityId != activeCityId) {
            cachedBranchRelicCityId = activeCityId
            cachedCityBranches = CityAndChainCatalog.branchesForCity(activeCityId)
            cachedCityRelics = MegaContentCatalog.worldRelics.filter { it.cityId == activeCityId }
        }
        if (state.chainBranches !== cachedChainBranchesRef) {
            cachedChainBranchesRef = state.chainBranches
            ownedBranchesById.clear()
            for (bs in state.chainBranches) ownedBranchesById[bs.id] = bs
        }
        for (br in cachedCityBranches) {
            if (!isVisible(br.worldX, br.worldZ, 6.5f, camX, camZ, lookX, lookZ, 82f * drawScale)) continue
            val brState = ownedBranchesById[br.id]
            drawChainBranch3D(br, brState, state.simTimeSec, isWithinDistSq(br.worldX, br.worldZ, camX, camZ, 196f * detailSqScale))
        }

        // Collectible 3D World Relics in active city (20 per city!)
        for (rIdx in cachedCityRelics.indices) {
            val relic = cachedCityRelics[rIdx]
            if (relic.id in state.collectedRelics) continue
            if (!isVisible(relic.worldX, relic.worldZ, 1.4f, camX, camZ, lookX, lookZ, 38f * drawScale)) continue
            drawWorldRelic3D(relic, state.simTimeSec, rIdx)
        }

        // Active 3D Race Gate Ring / Sky Ring Checkpoint
        state.activeRace?.let { race ->
            if (isVisible(race.targetX, race.targetZ, 5.0f, camX, camZ, lookX, lookZ, 115f * drawScale)) {
                drawRaceGate3D(race.targetX, race.targetY, race.targetZ, race.requiresAircraft, state.simTimeSec)
            }
        }

        // Sandbox Props (Frustum + Distance Culled + LOD + Wind Sway)
        for (tile in state.tiles.values) {
            val tx = tile.gridX.toFloat()
            val tz = tile.gridY.toFloat()
            if (isVisible(tx, tz, 2.6f, camX, camZ, lookX, lookZ, 30f * drawScale)) {
                val propHigh = isWithinDistSq(tx, tz, camX, camZ, 225f * detailSqScale)
                drawSandboxProp3D(tile, state.simTimeSec, isNight, propHigh, weather.windStrength)
            }
        }

        // Refresh cached habitat bounds & aquatic list only when habitats list reference changes
        if (state.habitats !== cachedHabsRef) {
            cachedHabsRef = state.habitats
            val aqua = ArrayList<HabitatEntity>(8)
            var minX = 999f; var maxX = -999f; var minZ = 999f; var maxZ = -999f
            for (h in state.habitats) {
                val hx = h.gridX.toFloat()
                val hz = h.gridY.toFloat()
                if (hx < minX) minX = hx
                if (hx > maxX) maxX = hx
                if (hz < minZ) minZ = hz
                if (hz > maxZ) maxZ = hz
                if (h.type.isAquatic) aqua.add(h)
            }
            habBoundMinX = minX
            habBoundMaxX = maxX
            habBoundMinZ = minZ
            habBoundMaxZ = maxZ
            cachedAquaticHabs = aqua
        }

        val nearAnyHabitat = state.habitats.isNotEmpty() &&
            camX >= habBoundMinX - 36f && camX <= habBoundMaxX + 36f &&
            camZ >= habBoundMinZ - 36f && camZ <= habBoundMaxZ + 36f

        // Prevent unbounded growth of cached creature animation and plant CSV maps across long sessions
        if (animStates.size > 110) animStates.clear()
        if (plantIdCache.size > 48) plantIdCache.clear()

        // 3D Habitats + Sculpted Articulated Birds & Fish + Breeding Nest Boxes & Eggs (O(1) skipped outdoors!)
        if (nearAnyHabitat) {
            for (bucket in creaturesByHab.values) bucket.clear()
            for (c in state.creatures) {
                creaturesByHab.getOrPut(c.habitatId) { ArrayList(6) }.add(c)
            }
            for (bucket in eggsByHab.values) bucket.clear()
            for (e in state.eggs) {
                eggsByHab.getOrPut(e.habitatId) { ArrayList(4) }.add(e)
            }

            for (hab in state.habitats) {
                val hx = hab.gridX.toFloat()
                val hz = hab.gridY.toFloat()
                if (!isVisible(hx, hz, 3.4f, camX, camZ, lookX, lookZ, 26f * drawScale)) continue
                val dx = hx - camX
                val dz = hz - camZ
                val dSq = dx * dx + dz * dz
                val highDetail = dSq < 36f * detailSqScale // within ~6m -> render full facial/micro detail
                val farLod = dSq > 225f * detailSqScale    // beyond ~15m -> ultra-light silhouette LOD
                val inhabitants = creaturesByHab[hab.id].orEmpty()
                val eggsHere = eggsByHab[hab.id].orEmpty()
                if (hab.type.isAquatic) {
                    drawAquaticHabitatOpaque(hab, inhabitants, state.simTimeSec, hab.id == state.selectedHabitatId, highDetail, farLod)
                } else {
                    drawBirdHabitat3D(hab, inhabitants, eggsHere, state.simTimeSec, hab.id == state.selectedHabitatId, highDetail, farLod)
                }
            }
        }

        // Bobbing Harbor Fishing Boat, Sailboat & Lighthouse Lantern Core + Open-Sea Ship Fleet (skipped indoors)
        if (!indoorFarSkip) {
            drawHarborBoatsAndBeacon(state.simTimeSec, camX, camZ, lookX, lookZ, isNight, isSunset, weather.waveAmpMul, drawScale)
            if (!modalOpen) {
                drawSeaShipFleet(state.simTimeSec, camX, camZ, lookX, lookZ, weather.waveAmpMul, drawScale, detailSqScale)
            }
        }

        // Lively Neighborhood Pedestrians patrolling across the XL boulevard (West Plaza <-> East Vet Clinic)
        val p1Cycle = (state.simTimeSec * 1.12f) % 80f
        val ped1X = if (p1Cycle < 40f) -22f + p1Cycle else 18f - (p1Cycle - 40f)
        val ped1Yaw = if (p1Cycle < 40f) 90f else -90f

        val p2Cycle = (state.simTimeSec * 0.94f + 16f) % 70f
        val ped2X = if (p2Cycle < 35f) 43f - p2Cycle else 8f + (p2Cycle - 35f)
        val ped2Yaw = if (p2Cycle < 35f) -90f else 90f

        val p3Cycle = (state.simTimeSec * 0.88f + 9f) % 96f
        val ped3X = if (p3Cycle < 48f) -12f + p3Cycle else 36f - (p3Cycle - 48f)
        val ped3Yaw = if (p3Cycle < 48f) 90f else -90f

        if (isVisible(ped1X, 3.55f, 1.8f, camX, camZ, lookX, lookZ, 22f * drawScale)) {
            drawArticulatedPerson3D(
                x = ped1X,
                z = 3.55f,
                facingYawDeg = ped1Yaw,
                walkSpeed = 1.0f,
                shirtColor = COL_PED1_SHIRT,
                pantsColor = COL_PED1_PANTS,
                hairColor = COL_PED1_HAIR,
                isThief = false,
                hasCarryBag = false,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 0f,
                hasCap = true,
                highDetail = isWithinDistSq(ped1X, 3.55f, camX, camZ, 36f * detailSqScale)
            )
        }
        if (isVisible(ped2X, 4.25f, 1.8f, camX, camZ, lookX, lookZ, 22f * drawScale)) {
            drawArticulatedPerson3D(
                x = ped2X,
                z = 4.25f,
                facingYawDeg = ped2Yaw,
                walkSpeed = 0.95f,
                shirtColor = COL_PED2_SHIRT,
                pantsColor = COL_PED2_PANTS,
                hairColor = COL_PED2_HAIR,
                isThief = false,
                hasCarryBag = true,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 1.8f,
                hairStyle = 1,
                highDetail = isWithinDistSq(ped2X, 4.25f, camX, camZ, 36f * detailSqScale)
            )
        }
        if (isVisible(ped3X, 11.8f, 1.8f, camX, camZ, lookX, lookZ, 22f * drawScale)) {
            drawArticulatedPerson3D(
                x = ped3X,
                z = 11.8f,
                facingYawDeg = ped3Yaw,
                walkSpeed = 0.82f,
                shirtColor = COL_PED3_SHIRT,
                pantsColor = COL_PED3_PANTS,
                hairColor = COL_PED3_HAIR,
                isThief = false,
                hasCarryBag = false,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 3.1f,
                hairStyle = 2,
                hasGlasses = true,
                highDetail = isWithinDistSq(ped3X, 11.8f, camX, camZ, 36f * detailSqScale)
            )
        }

        // Dense Metropolis Sidewalk Crowds (preset + adaptive scaled count, frustum + distance culled, skipped indoors/modals)
        val crowdCap = if (indoorFarSkip || modalOpen) 0 else (CITY_CROWD_ROUTES.size * preset.crowdScale * adaptiveQuality).toInt().coerceIn(1, CITY_CROWD_ROUTES.size)
        for (i in 0 until crowdCap) {
            val cr = CITY_CROWD_ROUTES[i]
            val dxSpan = cr.x2 - cr.x1
            val dzSpan = cr.z2 - cr.z1
            val len = cr.routeLen
            val travelSec = len / cr.speed
            val doubleCycle = travelSec * 2f
            val tMod = (state.simTimeSec + cr.phase) % doubleCycle
            val forward = tMod < travelSec
            val u = if (forward) (tMod / travelSec) else (2f - tMod / travelSec)
            val px = cr.x1 + dxSpan * u
            val pz = cr.z1 + dzSpan * u
            if (!isVisible(px, pz, 1.8f, camX, camZ, lookX, lookZ, 32f * drawScale)) continue
            val yaw = if (forward) cr.yawFwd else cr.yawBack
            if (isWithinDistSq(px, pz, camX, camZ, 100f * detailSqScale)) {
                drawArticulatedPerson3D(
                    x = px,
                    z = pz,
                    facingYawDeg = yaw,
                    walkSpeed = cr.speed,
                    shirtColor = cr.shirt,
                    pantsColor = cr.pants,
                    hairColor = cr.hair,
                    isThief = false,
                    hasCarryBag = cr.hasBag,
                    hasApron = false,
                    time = state.simTimeSec,
                    phaseOffset = cr.phase,
                    hairStyle = i % 3,
                    hasCap = (i % 5 == 0),
                    highDetail = isWithinDistSq(px, pz, camX, camZ, 36f * detailSqScale)
                )
            } else {
                drawCrowdPersonLite(px, pz, yaw, cr.speed, cr.shirt, cr.pants, cr.hair, state.simTimeSec, cr.phase)
            }
        }

        // Live Moving Avenue & Boulevard City Traffic synced 1:1 with CityTrafficManager physics!
        val poses = com.example.game.model.CityTrafficManager.poses
        val trafficCap = if (indoorFarSkip || modalOpen) 0 else (poses.size * preset.trafficScale * adaptiveQuality).toInt().coerceIn(1, poses.size)
        for (i in 0 until trafficCap) {
            val pose = poses[i]
            if (!pose.active) continue
            if (!isVisible(pose.x, pose.z, 3.2f, camX, camZ, lookX, lookZ, 48f * drawScale)) continue
            drawVehicle3D(
                type = pose.vehicle,
                x = pose.x,
                y = 0f,
                z = pose.z,
                yawDeg = pose.yawDeg,
                time = state.simTimeSec,
                highDetail = isWithinDistSq(pose.x, pose.z, camX, camZ, 169f * detailSqScale),
                wheelSpinDeg = pose.wheelSpinDeg
            )
        }
        if (!indoorFarSkip) {
            for (i in PARKED_CITY_CARS.indices) {
                val pc = PARKED_CITY_CARS[i]
                if (!isVisible(pc.x, pc.z, 2.5f, camX, camZ, lookX, lookZ, 36f * drawScale)) continue
                drawVehicle3D(
                    type = pc.vehicle,
                    x = pc.x,
                    y = 0f,
                    z = pc.z,
                    yawDeg = pc.yawDeg,
                    time = state.simTimeSec,
                    highDetail = false
                )
            }
        }

        // Veterinarian Dr. Selin inside Veteriner Kliniği (X = 40.5, Z = -3.5)
        if (isVisible(40.5f, -3.5f, 2.0f, camX, camZ, lookX, lookZ, 36f)) {
            val vetLook = Math.toDegrees(atan2((camX - 40.5f).toDouble(), (camZ - (-3.5f)).toDouble())).toFloat()
                .let { deg ->
                    var d = deg % 360f
                    if (d > 180f) d -= 360f
                    if (d < -180f) d += 360f
                    d.coerceIn(-38f, 38f)
                }
            drawArticulatedPerson3D(
                x = 40.5f,
                z = -3.5f,
                facingYawDeg = 0f,
                walkSpeed = 0f,
                shirtColor = Color(0xFFF6F9FC),
                pantsColor = Color(0xFF1F6E7A),
                hairColor = Color(0xFF4E342E),
                isThief = false,
                hasCarryBag = false,
                hasApron = true,
                time = state.simTimeSec,
                phaseOffset = 0.7f,
                headLookOffsetDeg = vetLook,
                hairStyle = 1,
                hasGlasses = true,
                highDetail = isWithinDistSq(40.5f, -3.5f, camX, camZ, 49f * detailSqScale)
            )
        }

        // Komiser Kaya inside Polis Karakolu (X = -42.0, Z = -3.8)
        if (isVisible(-42.0f, -3.8f, 2.2f, camX, camZ, lookX, lookZ, 38f)) {
            val copLook = Math.toDegrees(atan2((camX - (-42.0f)).toDouble(), (camZ - (-3.8f)).toDouble())).toFloat()
                .let { deg ->
                    var d = deg % 360f
                    if (d > 180f) d -= 360f
                    if (d < -180f) d += 360f
                    d.coerceIn(-40f, 40f)
                }
            drawArticulatedPerson3D(
                x = -42.0f,
                z = -3.8f,
                facingYawDeg = 0f,
                walkSpeed = 0f,
                shirtColor = Color(0xFF142A4F),
                pantsColor = Color(0xFF0E1B33),
                hairColor = Color(0xFF2B2623),
                isThief = false,
                hasCarryBag = true,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 0.3f,
                headLookOffsetDeg = copLook,
                isPolice = true,
                highDetail = isWithinDistSq(-42.0f, -3.8f, camX, camZ, 49f * detailSqScale)
            )
        }

        // Usta Kemal inside Şehir Oto & Motor Galerisi (X = 62.5, Z = -3.8)
        if (isVisible(62.5f, -3.8f, 2.2f, camX, camZ, lookX, lookZ, 38f)) {
            val dealerLook = Math.toDegrees(atan2((camX - 62.5f).toDouble(), (camZ - (-3.8f)).toDouble())).toFloat()
                .let { deg ->
                    var d = deg % 360f
                    if (d > 180f) d -= 360f
                    if (d < -180f) d += 360f
                    d.coerceIn(-40f, 40f)
                }
            drawArticulatedPerson3D(
                x = 62.5f,
                z = -3.8f,
                facingYawDeg = 0f,
                walkSpeed = 0f,
                shirtColor = Color(0xFFE65100),
                pantsColor = Color(0xFF263238),
                hairColor = Color(0xFF3E2723),
                isThief = false,
                hasCarryBag = false,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 1.4f,
                headLookOffsetDeg = dealerLook,
                hasCap = true,
                highDetail = isWithinDistSq(62.5f, -3.8f, camX, camZ, 49f * detailSqScale)
            )
        }

        // Active City Cargo Drop Recipient, Optional Scammer Impersonator & Glowing Beacon
        val contract = state.activeCargoContract
        if (contract != null && isVisible(contract.targetX, contract.targetZ, 4.0f, camX, camZ, lookX, lookZ, 95f)) {
            val recYaw = Math.toDegrees(atan2((camX - contract.targetX).toDouble(), (camZ - contract.targetZ).toDouble())).toFloat()
            drawArticulatedPerson3D(
                x = contract.targetX,
                z = contract.targetZ,
                facingYawDeg = recYaw,
                walkSpeed = 0f,
                shirtColor = Color(0xFF2E7D6B),
                pantsColor = Color(0xFF263238),
                hairColor = Color(0xFF3B2A20),
                isThief = false,
                hasCarryBag = false,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 0.8f,
                highDetail = isWithinDistSq(contract.targetX, contract.targetZ, camX, camZ, 49f * detailSqScale)
            )
            if (contract.hasScammer && !contract.scammerExposed) {
                val sx = contract.targetX + contract.scammerOffsetX
                val sz = contract.targetZ + contract.scammerOffsetZ
                val scamYaw = Math.toDegrees(atan2((camX - sx).toDouble(), (camZ - sz).toDouble())).toFloat()
                drawArticulatedPerson3D(
                    x = sx,
                    z = sz,
                    facingYawDeg = scamYaw,
                    walkSpeed = 0f,
                    shirtColor = Color(0xFF282C34),
                    pantsColor = Color(0xFF1A1E24),
                    hairColor = Color(0xFF1F1A17),
                    isThief = false,
                    hasCarryBag = false,
                    hasApron = false,
                    time = state.simTimeSec,
                    phaseOffset = 2.1f,
                    hasGlasses = true,
                    hasCap = true,
                    highDetail = isWithinDistSq(sx, sz, camX, camZ, 49f * detailSqScale)
                )
                textures.bind(TexSlot.WHITE)
                drawPrimitive(
                    unitCone,
                    sx,
                    2.18f + sin(state.simTimeSec * 4.8f) * 0.08f,
                    sz,
                    0.20f,
                    0.28f,
                    0.20f,
                    Color(0xFFFF5722),
                    rotY = state.simTimeSec * 90f,
                    mat = MatId.EMISSIVE
                )
            }
            textures.bind(TexSlot.WHITE)
            val floatY = 2.45f + sin(state.simTimeSec * 3.5f) * 0.14f
            drawPrimitive(unitCube, contract.targetX, floatY, contract.targetZ, 0.42f, 0.36f, 0.42f, Color(0xFFFFB300), rotY = state.simTimeSec * 68f, mat = MatId.EMISSIVE)
            drawPrimitive(unitCylinder, contract.targetX, 0.05f, contract.targetZ, 1.35f, 0.04f, 1.35f, Color(0xFF26D07C), mat = MatId.EMISSIVE)
        }

        // Delivery Courier NPC (walking in with parcel, waiting for 4-digit SMS code, or leaving)
        val courier = state.activeCourier
        if (courier != null && isVisible(courier.worldX, courier.worldZ, 2.0f, camX, camZ, lookX, lookZ, 44f)) {
            val courTargetX = when (courier.phase) {
                CourierPhase.WALKING_IN -> 4.9f - courier.worldX
                CourierPhase.WAITING_CODE -> camX - courier.worldX
                CourierPhase.WALKING_OUT -> 13.5f - courier.worldX
            }
            val courTargetZ = when (courier.phase) {
                CourierPhase.WALKING_IN -> -0.45f - courier.worldZ
                CourierPhase.WAITING_CODE -> camZ - courier.worldZ
                CourierPhase.WALKING_OUT -> 7.4f - courier.worldZ
            }
            val courYaw = Math.toDegrees(atan2(courTargetX.toDouble(), courTargetZ.toDouble())).toFloat()
            drawArticulatedPerson3D(
                x = courier.worldX,
                z = courier.worldZ,
                facingYawDeg = courYaw,
                walkSpeed = if (courier.phase == CourierPhase.WAITING_CODE) 0f else 1.15f,
                shirtColor = Color(0xFFE66C2C),
                pantsColor = Color(0xFF22303C),
                hairColor = Color(0xFF2B201A),
                isThief = false,
                hasCarryBag = courier.phase == CourierPhase.WALKING_IN,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 0.6f,
                hasCap = true,
                highDetail = isWithinDistSq(courier.worldX, courier.worldZ, camX, camZ, 49f * detailSqScale)
            )
            if (courier.phase == CourierPhase.WAITING_CODE) {
                textures.bind(TexSlot.WHITE)
                drawPrimitive(
                    unitCone,
                    courier.worldX,
                    2.12f + sin(state.simTimeSec * 5.2f) * 0.05f,
                    courier.worldZ,
                    0.16f,
                    0.22f,
                    0.16f,
                    Color(0xFFFFB300),
                    rotZ = 180f,
                    mat = MatId.EMISSIVE
                )
            }
        }

        // Hired Staff NPCs (Cashier behind checkout counter & Care Apprentice patrolling between cages and tanks!)
        if (state.player.hasCashier && isVisible(7.0f, -2.18f, 1.8f, camX, camZ, lookX, lookZ, 30f)) {
            val cashierLook = Math.toDegrees(atan2((camX - 7.0f).toDouble(), (camZ - (-2.18f)).toDouble())).toFloat()
                .let { deg ->
                    var d = deg % 360f
                    if (d > 180f) d -= 360f
                    if (d < -180f) d += 360f
                    d.coerceIn(-35f, 35f)
                }
            drawArticulatedPerson3D(
                x = 7.0f,
                z = -2.18f,
                facingYawDeg = 0f,
                walkSpeed = 0f,
                shirtColor = Color(0xFF1F6E7A),
                pantsColor = Color(0xFF263238),
                hairColor = Color(0xFF2D1E17),
                isThief = false,
                hasCarryBag = false,
                hasApron = true,
                time = state.simTimeSec,
                phaseOffset = 1.2f,
                headLookOffsetDeg = cashierLook,
                hairStyle = 1,
                highDetail = isWithinDistSq(7.0f, -2.18f, camX, camZ, 49f * detailSqScale)
            )
        }
        val appCycle = (state.simTimeSec * 0.85f) % 16f
        val appWalking = appCycle < 6.0f || (appCycle in 8.0f..14.0f)
        val appX = when {
            appCycle < 6.0f -> 3.0f + appCycle
            appCycle < 8.0f -> 9.0f
            appCycle < 14.0f -> 9.0f - (appCycle - 8.0f)
            else -> 3.0f
        }
        val appYaw = when {
            appCycle < 6.0f -> 90f
            appCycle < 8.0f -> 180f // Checking the aquariums
            appCycle < 14.0f -> -90f
            else -> 180f // Checking the bird cages
        }
        if (state.player.hasApprentice && isVisible(appX, -4.8f, 1.8f, camX, camZ, lookX, lookZ, 30f)) {
            drawArticulatedPerson3D(
                x = appX,
                z = -4.8f,
                facingYawDeg = appYaw,
                walkSpeed = if (appWalking) 0.78f else 0f,
                shirtColor = Color(0xFFE07A5F),
                pantsColor = Color(0xFF2B3A42),
                hairColor = Color(0xFF4A3121),
                isThief = false,
                hasCarryBag = false,
                hasApron = true,
                time = state.simTimeSec,
                phaseOffset = 2.4f,
                headLookOffsetDeg = if (appWalking) 0f else sin(state.simTimeSec * 1.4f) * 20f,
                hairStyle = 0,
                highDetail = isWithinDistSq(appX, -4.8f, camX, camZ, 49f * detailSqScale)
            )
        }

        // Browsing Shop Visitor near display aisles when shop is open
        if (state.player.shopOpen && isVisible(3.2f, -4.4f, 1.8f, camX, camZ, lookX, lookZ, 28f)) {
            val browseYaw = 180f + sin(state.simTimeSec * 0.45f) * 38f
            drawArticulatedPerson3D(
                x = 3.2f,
                z = -4.4f,
                facingYawDeg = browseYaw,
                walkSpeed = 0f,
                shirtColor = Color(0xFF5E8B7E),
                pantsColor = Color(0xFF2E3A46),
                hairColor = Color(0xFF5A3E2B),
                isThief = false,
                hasCarryBag = false,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 0.9f,
                headLookOffsetDeg = sin(state.simTimeSec * 1.1f) * 22f,
                hairStyle = 2,
                hasGlasses = true,
                highDetail = isWithinDistSq(3.2f, -4.4f, camX, camZ, 49f * detailSqScale)
            )
        }

        // Active Shop Customer facing the counter & looking naturally toward the player with unique outfit/style!
        val cust = state.activeCustomer
        if (cust != null) {
            val toPlayerYaw = Math.toDegrees(atan2((camX - 6.8f).toDouble(), (camZ - (-0.6f)).toDouble())).toFloat()
            val headTurn = (toPlayerYaw - 180f).let { deg ->
                var d = deg % 360f
                if (d > 180f) d -= 360f
                if (d < -180f) d += 360f
                d.coerceIn(-40f, 40f)
            }
            val custHash = abs(cust.id.hashCode())
            val shirtPalette = if (cust.isVip) VIP_SHIRTS else CUST_SHIRTS
            val custShirt = shirtPalette[custHash % shirtPalette.size]
            val custPants = PANTS_PALETTE[(custHash / 3) % PANTS_PALETTE.size]
            val custHair = HAIR_PALETTE[(custHash / 5) % HAIR_PALETTE.size]
            val custStyle = (custHash / 7) % 3
            val custGlasses = cust.isVip || (custHash % 4 == 0)
            val custCap = !cust.isVip && (custHash % 5 == 0)
            drawArticulatedPerson3D(
                x = 6.8f,
                z = -0.6f,
                facingYawDeg = 180f,
                walkSpeed = 0f,
                shirtColor = custShirt,
                pantsColor = custPants,
                hairColor = custHair,
                isThief = false,
                hasCarryBag = true,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 0.5f,
                headLookOffsetDeg = headTurn,
                hairStyle = custStyle,
                hasGlasses = custGlasses,
                hasCap = custCap,
                highDetail = isWithinDistSq(6.8f, -0.6f, camX, camZ, 49f * detailSqScale)
            )
        }

        // Sneaky 3D Thief with distinctive witness clues (coat color, accessory & escape route)
        val thief = state.activeThief
        if (thief != null) {
            val isFleeing = thief.phase == ThiefPhase.FLEEING
            val tx = if (isFleeing) thief.escapeX - thief.worldX else thief.targetX - thief.worldX
            val tz = if (isFleeing) thief.escapeZ - thief.worldZ else thief.targetZ - thief.worldZ
            val thiefYaw = Math.toDegrees(atan2(tx.toDouble(), tz.toDouble())).toFloat()
            val thiefCoat = when (thief.coatColorLabel) {
                "Kırmızı Ceket" -> Color(0xFFC62828)
                "Lacivert Parka" -> Color(0xFF1B3A6B)
                "Yeşil Kapüşonlu" -> Color(0xFF235D3A)
                else -> Color(0xFF22272E)
            }
            drawArticulatedPerson3D(
                x = thief.worldX,
                z = thief.worldZ,
                facingYawDeg = thiefYaw,
                walkSpeed = if (isFleeing) 1.75f else 0.95f,
                shirtColor = thiefCoat,
                pantsColor = Color(0xFF14171A),
                hairColor = Color(0xFF111315),
                isThief = true,
                hasCarryBag = true,
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 0.2f,
                hasGlasses = thief.accessoryLabel.contains("Gözlüğü"),
                hasCap = thief.accessoryLabel.contains("Bere"),
                hasStolenPetCage = isFleeing && thief.stolenCreatureName.isNotBlank(),
                highDetail = isWithinDistSq(thief.worldX, thief.worldZ, camX, camZ, 49f * detailSqScale)
            )
        }

        // Maliye & Belediye Polisi (Tax Enforcement Officer + Parked Street Patrol Cruiser)
        val police = state.activePolice
        if (police != null) {
            val polPhase = police.phase.name
            val isLeaving = polPhase == "LEAVING"
            val isWaiting = polPhase == "WAITING_CITATIONS"
            val targetX = if (isLeaving) 11.4f - police.worldX else camX - police.worldX
            val targetZ = if (isLeaving) 7.4f - police.worldZ else camZ - police.worldZ
            val polYaw = Math.toDegrees(atan2(targetX.toDouble(), targetZ.toDouble())).toFloat()
            drawArticulatedPerson3D(
                x = police.worldX,
                z = police.worldZ,
                facingYawDeg = polYaw,
                walkSpeed = when (polPhase) {
                    "ARRESTING" -> 1.65f
                    "APPROACHING", "LEAVING" -> 1.15f
                    else -> 0f
                },
                shirtColor = Color(0xFF142A4F),
                pantsColor = Color(0xFF0E1B33),
                hairColor = Color(0xFF221D1A),
                isThief = false,
                hasCarryBag = isWaiting || polPhase == "APPROACHING",
                hasApron = false,
                time = state.simTimeSec,
                phaseOffset = 0.4f,
                hasGlasses = true,
                isPolice = true,
                highDetail = isWithinDistSq(police.worldX, police.worldZ, camX, camZ, 49f * detailSqScale)
            )

            // Parked 3D Police Patrol Car along neighborhood boulevard curb
            if (isVisible(11.4f, 8.6f, 2.5f, camX, camZ, lookX, lookZ, 44f)) {
                drawPoliceCruiser3D(x = 11.4f, z = 8.6f, time = state.simTimeSec)
            }
        }

        // Remote Online Co-Op Players (rendered in the same city with cyan/gold halo beacon)
        for (rp in state.coopPlayers) {
            if (rp.userId == state.coopMyUserId || rp.cityId != state.player.currentCityId) continue
            if (!isVisible(rp.x, rp.z, 3.2f, camX, camZ, lookX, lookZ, 96f * drawScale)) continue
            val isHi = isWithinDistSq(rp.x, rp.z, camX, camZ, 260f * detailSqScale)
            if (rp.vehicle != VehicleType.NONE) {
                drawVehicle3D(
                    type = rp.vehicle,
                    x = rp.x,
                    y = rp.y,
                    z = rp.z,
                    yawDeg = 180f - rp.yawDeg,
                    time = state.simTimeSec,
                    highDetail = isHi
                )
            } else {
                drawArticulatedPerson3D(
                    x = rp.x,
                    z = rp.z,
                    baseY = rp.y,
                    facingYawDeg = 180f - rp.yawDeg,
                    walkSpeed = rp.walkSpeed,
                    shirtColor = com.example.game.coop.CoopAvatarPalette.colorForIndex(rp.shirtIndex),
                    pantsColor = Color(0xFF1E2A38),
                    hairColor = Color(0xFF2B201A),
                    isThief = false,
                    hasCarryBag = false,
                    hasApron = false,
                    time = state.simTimeSec,
                    phaseOffset = (rp.userId.hashCode() and 0xFF) * 0.05f,
                    hasGlasses = rp.wearingGlasses,
                    hasCap = rp.wearingCap,
                    highDetail = isHi
                )
            }
            textures.bind(TexSlot.WHITE)
            val beaconBaseY = rp.y + if (rp.vehicle != VehicleType.NONE) 2.75f else 2.28f
            val bob = sin(state.simTimeSec * 4.2f + (rp.userId.hashCode() and 0x1F) * 0.2f) * 0.09f
            val beaconCol = if (rp.emoteText.isNotBlank()) Color(0xFFFFD54F) else Color(0xFF00E5FF)
            drawPrimitive(
                unitCube,
                rp.x,
                beaconBaseY + bob,
                rp.z,
                0.24f,
                0.24f,
                0.24f,
                beaconCol,
                rotX = 45f,
                rotY = state.simTimeSec * 90f,
                mat = MatId.EMISSIVE
            )
            drawPrimitive(
                unitCylinderLow,
                rp.x,
                rp.y + 0.05f,
                rp.z,
                1.05f,
                0.04f,
                1.05f,
                beaconCol,
                alpha = 0.72f,
                mat = MatId.EMISSIVE
            )
        }

        // ============================================================
        // PASS 2: GROUND CONTACT SHADOWS, TRANSLUCENT GLASS & BUBBLES
        // ============================================================
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        GLES20.glDepthMask(false)

        textures.bind(TexSlot.WHITE)
        if (nearAnyHabitat) {
            for (hab in state.habitats) {
                val hx = hab.gridX.toFloat()
                val hz = hab.gridY.toFloat()
                if (!isVisible(hx, hz, 3.4f, camX, camZ, lookX, lookZ, 24f)) continue
                val floorY = if (hab.zone.name == "UPSTAIRS") 4.13f else 0f
                val w = when {
                    hab.type.name.startsWith("POND") -> 3.2f
                    hab.type.isAquatic -> 1.85f
                    hab.type.name.startsWith("AVIARY") -> 2.45f
                    else -> 1.25f
                }
                val d = if (hab.type.isAquatic && !hab.type.name.startsWith("POND")) 1.15f else w
                drawPrimitive(unitCylinderLow, hx, floorY + 0.012f, hz, w, 0.015f, d, Color.Black, alpha = 0.24f)
            }
        }
        if (isVisible(ped1X, 3.55f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, ped1X, 0.07f, 3.55f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (isVisible(ped2X, 4.25f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, ped2X, 0.07f, 4.25f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (isVisible(ped3X, 11.8f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, ped3X, 0.09f, 11.8f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (isVisible(40.5f, -3.5f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, 40.5f, 0.012f, -3.5f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (isVisible(-42.0f, -3.8f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, -42.0f, 0.012f, -3.8f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (isVisible(62.5f, -3.8f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, 62.5f, 0.012f, -3.8f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (courier != null) {
            drawPrimitive(unitCylinderLow, courier.worldX, 0.014f, courier.worldZ, 0.74f, 0.015f, 0.74f, Color.Black, alpha = 0.25f)
        }
        if (contract != null && isVisible(contract.targetX, contract.targetZ, 2.0f, camX, camZ, lookX, lookZ, 48f)) {
            drawPrimitive(unitCylinderLow, contract.targetX, 0.014f, contract.targetZ, 0.76f, 0.015f, 0.76f, Color.Black, alpha = 0.26f)
        }
        if (state.player.hasCashier && isVisible(7.0f, -2.18f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, 7.0f, 0.012f, -2.18f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (state.player.hasApprentice && isVisible(appX, -4.8f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, appX, 0.012f, -4.8f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (state.player.shopOpen && isVisible(3.2f, -4.4f, 1.5f, camX, camZ, lookX, lookZ, 18f)) {
            drawPrimitive(unitCylinderLow, 3.2f, 0.012f, -4.4f, 0.72f, 0.015f, 0.72f, Color.Black, alpha = 0.24f)
        }
        if (state.activeCustomer != null && isVisible(6.8f, -0.6f, 1.5f, camX, camZ, lookX, lookZ, 24f)) {
            drawPrimitive(unitCylinderLow, 6.8f, 0.012f, -0.6f, 0.76f, 0.015f, 0.76f, Color.Black, alpha = 0.26f)
        }
        if (thief != null) {
            drawPrimitive(unitCylinderLow, thief.worldX, 0.015f, thief.worldZ, 0.80f, 0.015f, 0.80f, Color.Black, alpha = 0.28f)
        }
        if (police != null) {
            drawPrimitive(unitCylinderLow, police.worldX, 0.015f, police.worldZ, 0.80f, 0.015f, 0.80f, Color.Black, alpha = 0.28f)
        }
        // Soft Ground Contact Shadows under Moving Traffic, Patrol Cruiser, Parked Cars & Garden Props
        val renderContactShadows = !modalOpen && preset != GraphicsPreset.TURBO && preset != GraphicsPreset.ECO && adaptiveQuality >= 0.76f
        if (renderContactShadows && !indoorFarSkip) {
            val trafficCap = com.example.game.model.CityTrafficManager.poses.size
            for (i in 0 until trafficCap) {
                val pose = com.example.game.model.CityTrafficManager.poses[i]
                if (!pose.active) continue
                if (!isVisible(pose.x, pose.z, 2.4f, camX, camZ, lookX, lookZ, 34f * drawScale)) continue
                val isLong = pose.vehicle == VehicleType.CONTAINER_HAULER || pose.vehicle == VehicleType.PANEL_VAN
                val sx = if (kotlin.math.abs(pose.yawDeg) > 45f && kotlin.math.abs(pose.yawDeg) < 135f) (if (isLong) 5.2f else 3.8f) else 2.2f
                val sz = if (kotlin.math.abs(pose.yawDeg) > 45f && kotlin.math.abs(pose.yawDeg) < 135f) 2.2f else (if (isLong) 5.2f else 3.8f)
                drawPrimitive(unitCylinderLow, pose.x, 0.025f, pose.z, sx, 0.014f, sz, Color.Black, alpha = 0.24f)
            }
            val pSpeed = if (state.activeThief != null) 10.5f else 6.8f
            val pMod = (state.simTimeSec * pSpeed) % 320f
            val pEast = pMod < 160f
            val pX = if (pEast) (-65f + pMod) else (95f - (pMod - 160f))
            val pZ = if (pEast) 9.2f else 6.6f
            if (isVisible(pX, pZ, 2.4f, camX, camZ, lookX, lookZ, 40f * drawScale)) {
                drawPrimitive(unitCylinderLow, pX, 0.025f, pZ, 4.2f, 0.014f, 2.1f, Color.Black, alpha = 0.26f)
            }
            if (isVisible(-38.0f, 8.6f, 2.4f, camX, camZ, lookX, lookZ, 32f * drawScale)) {
                drawPrimitive(unitCylinderLow, -38.0f, 0.025f, 8.6f, 4.2f, 0.014f, 2.1f, Color.Black, alpha = 0.24f)
            }
            for (i in PARKED_CITY_CARS.indices) {
                val pc = PARKED_CITY_CARS[i]
                if (isVisible(pc.x, pc.z, 2.2f, camX, camZ, lookX, lookZ, 28f * drawScale)) {
                    drawPrimitive(unitCylinderLow, pc.x, 0.022f, pc.z, 3.6f, 0.014f, 2.0f, Color.Black, alpha = 0.22f)
                }
            }
        }
        if (renderContactShadows) {
            for (tile in state.tiles.values) {
                val tx = tile.gridX.toFloat()
                val tz = tile.gridY.toFloat()
                if (isVisible(tx, tz, 1.8f, camX, camZ, lookX, lookZ, 22f * drawScale)) {
                    drawPrimitive(unitCylinderLow, tx, 0.014f, tz, 1.65f, 0.012f, 1.65f, Color.Black, alpha = 0.20f)
                }
            }
        }

        GLES20.glDisable(GLES20.GL_CULL_FACE)
        if (isVisible(15f, -4f, 44f, camX, camZ, lookX, lookZ, 48f * drawScale)) {
            staticGlassMesh?.let { gMesh ->
                if (uModelLoc >= 0) GLES20.glUniformMatrix4fv(uModelLoc, 1, false, identityMatrix, 0)
                if (uMvpLoc >= 0) GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, vpMatrix, 0)
                setTintAndMat(1f, 1f, 1f, 0.26f, MatId.GLASS)
                drawMesh(gMesh)
            }
        }

        if (nearAnyHabitat && cachedAquaticHabs.isNotEmpty()) {
            for (hab in cachedAquaticHabs) {
                val hx = hab.gridX.toFloat()
                val hz = hab.gridY.toFloat()
                if (isVisible(hx, hz, 3.4f, camX, camZ, lookX, lookZ, 24f * drawScale)) {
                    drawAquaticGlassAndBubbles(hab, state.simTimeSec, highDetail = isWithinDistSq(hx, hz, camX, camZ, 49f * detailSqScale))
                }
            }
        }
        // Rotating translucent Lighthouse beacon beam
        if (isVisible(-24f, 32f, 12f, camX, camZ, lookX, lookZ, 58f)) {
            textures.bind(TexSlot.WHITE)
            val beamAlpha = if (isNight) 0.28f else if (isSunset) 0.20f else 0.08f
            val beamRot = state.simTimeSec * 42f
            drawPrimitive(unitCone, -24f, 10.1f, 32f, 2.2f, 11.5f, 2.2f, COL_WARM_BEAM, rotX = 90f, rotY = beamRot, alpha = beamAlpha, mat = MatId.EMISSIVE)
            drawPrimitive(unitCone, -24f, 10.1f, 32f, 2.2f, 11.5f, 2.2f, COL_WARM_BEAM, rotX = 90f, rotY = beamRot + 180f, alpha = beamAlpha, mat = MatId.EMISSIVE)
        }
        GLES20.glEnable(GLES20.GL_CULL_FACE)

        // 3D Particle Bursts (Feeding, Breeding, Cleaning, Cash Register, Sleep)
        particlePool?.let { pool ->
            textures.bind(TexSlot.WHITE)
            for (p in pool.items) {
                if (!p.active || p.maxLife <= 0f) continue
                if (!isVisible(p.worldX, p.worldZ, 0.4f, camX, camZ, lookX, lookZ, 20f)) continue
                val ratio = (p.life / p.maxLife).coerceIn(0f, 1f)
                val ps = p.size * (0.45f + 0.75f * ratio)
                drawPrimitive(unitSphereLow, p.worldX, p.worldY, p.worldZ, ps, ps, ps, p.color, alpha = ratio * 0.92f, mat = MatId.EMISSIVE)
            }
        }

        // Dynamic 3D Rain / Storm / Snow Precipitation (lightweight preset + adaptive capped streaks)
        if (weather == DynamicWeatherType.RAIN || weather == DynamicWeatherType.STORM || weather == DynamicWeatherType.SNOW) {
            drawWeatherPrecipitation3D(
                weather = weather,
                camX = camX,
                camY = camY,
                camZ = camZ,
                lookX = lookX,
                lookZ = lookZ,
                time = state.simTimeSec,
                cap = (preset.weatherParticleCap * adaptiveQuality).toInt().coerceAtLeast(10)
            )
        }

        GLES20.glDepthMask(true)
        GLES20.glDisable(GLES20.GL_BLEND)

        // ============================================================
        // PASS 3: FIRST-PERSON VEHICLE COCKPIT OR RIGHT HAND VIEWMODEL
        // ============================================================
        if (!isThirdPersonVehicle && activeCutscene == null) {
            drawFirstPersonHandViewmodel(state)
        }

        if (boundVboId > 0) {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
            boundVboId = 0
        }

        // Measure real render work BEFORE frame pacing for smooth EWMA adaptive quality scaling
        val renderWorkMs = (System.nanoTime() - frameStartNs) / 1_000_000f
        ewmaRenderMs = ewmaRenderMs * 0.90f + renderWorkMs * 0.10f
        val budgetMs = when {
            perf.targetFps <= 32 -> 28f
            perf.targetFps <= 48 -> 20f
            else -> 15.5f
        }
        if (ewmaRenderMs > budgetMs * 1.15f) {
            fastFrameStreak = 0
            slowFrameStreak++
            if (slowFrameStreak >= 12) {
                slowFrameStreak = 0
                if (adaptiveQuality > 0.50f) {
                    adaptiveQuality = (adaptiveQuality - 0.14f).coerceAtLeast(0.50f)
                }
                val nextRes = when {
                    adaptiveQuality <= 0.58f -> 0.66f
                    adaptiveQuality <= 0.72f -> 0.76f
                    adaptiveQuality <= 0.88f -> 0.86f
                    else -> 1.0f
                }
                if (nextRes != adaptiveResMul) {
                    adaptiveResMul = nextRes
                    onAdaptiveResScaleChanged?.invoke(nextRes)
                }
            }
        } else if (ewmaRenderMs < budgetMs * 0.74f) {
            slowFrameStreak = 0
            fastFrameStreak++
            if (fastFrameStreak >= 80) {
                fastFrameStreak = 0
                if (adaptiveQuality < 1.0f) {
                    adaptiveQuality = (adaptiveQuality + 0.10f).coerceAtMost(1.0f)
                }
                val nextRes = when {
                    adaptiveQuality >= 0.95f -> 1.0f
                    adaptiveQuality >= 0.80f -> 0.86f
                    adaptiveQuality >= 0.65f -> 0.76f
                    else -> 0.66f
                }
                if (nextRes != adaptiveResMul) {
                    adaptiveResMul = nextRes
                    onAdaptiveResScaleChanged?.invoke(nextRes)
                }
            }
        } else {
            slowFrameStreak = 0
            fastFrameStreak = 0
        }

        // Only sleep when capped below 55 FPS (let Choreographer/vsync handle 60 FPS without stutter)
        if (perf.targetFps < 55) {
            val targetMs = 1000L / perf.targetFps.coerceIn(30, 50)
            val sleepMs = targetMs - renderWorkMs.toLong()
            if (sleepMs in 1L..32L) {
                try {
                    Thread.sleep(sleepMs)
                } catch (_: InterruptedException) { }
            }
        }
    }

    // =====================================================================
    // HIERARCHICAL MATRIX STACK HELPERS
    // =====================================================================
    private fun pushRoot(x: Float, y: Float, z: Float, yawDeg: Float = 0f, pitchDeg: Float = 0f, rollDeg: Float = 0f) {
        stackTop = 0
        val m = matStack[0]
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, x, y, z)
        if (yawDeg != 0f) Matrix.rotateM(m, 0, yawDeg, 0f, 1f, 0f)
        if (pitchDeg != 0f) Matrix.rotateM(m, 0, pitchDeg, 1f, 0f, 0f)
        if (rollDeg != 0f) Matrix.rotateM(m, 0, rollDeg, 0f, 0f, 1f)
    }

    private fun pushChild(tx: Float, ty: Float, tz: Float, rx: Float = 0f, ry: Float = 0f, rz: Float = 0f) {
        val parent = matStack[stackTop]
        stackTop = (stackTop + 1).coerceAtMost(matStack.lastIndex)
        val child = matStack[stackTop]
        System.arraycopy(parent, 0, child, 0, 16)
        Matrix.translateM(child, 0, tx, ty, tz)
        if (ry != 0f) Matrix.rotateM(child, 0, ry, 0f, 1f, 0f)
        if (rx != 0f) Matrix.rotateM(child, 0, rx, 1f, 0f, 0f)
        if (rz != 0f) Matrix.rotateM(child, 0, rz, 0f, 0f, 1f)
    }

    private fun pop() {
        if (stackTop > 0) stackTop--
    }

    private fun drawLocalMesh(
        mesh: PrimitiveMesh,
        lx: Float,
        ly: Float,
        lz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        color: Color,
        rx: Float = 0f,
        ry: Float = 0f,
        rz: Float = 0f,
        alpha: Float = 1f,
        mat: Float = MatId.STANDARD
    ) {
        val parent = matStack[stackTop]
        val mm = modelMatrix
        if (rx == 0f && ry == 0f && rz == 0f) {
            mm[0] = parent[0] * sx; mm[1] = parent[1] * sx; mm[2] = parent[2] * sx; mm[3] = 0f
            mm[4] = parent[4] * sy; mm[5] = parent[5] * sy; mm[6] = parent[6] * sy; mm[7] = 0f
            mm[8] = parent[8] * sz; mm[9] = parent[9] * sz; mm[10] = parent[10] * sz; mm[11] = 0f
            mm[12] = parent[0] * lx + parent[4] * ly + parent[8] * lz + parent[12]
            mm[13] = parent[1] * lx + parent[5] * ly + parent[9] * lz + parent[13]
            mm[14] = parent[2] * lx + parent[6] * ly + parent[10] * lz + parent[14]
            mm[15] = 1f
        } else if (rx == 0f && rz == 0f) {
            val rad = ry * DEG_TO_RAD
            val c = cos(rad)
            val s = sin(rad)
            val p0 = parent[0]; val p1 = parent[1]; val p2 = parent[2]
            val p8 = parent[8]; val p9 = parent[9]; val p10 = parent[10]
            mm[0] = (p0 * c - p8 * s) * sx; mm[1] = (p1 * c - p9 * s) * sx; mm[2] = (p2 * c - p10 * s) * sx; mm[3] = 0f
            mm[4] = parent[4] * sy; mm[5] = parent[5] * sy; mm[6] = parent[6] * sy; mm[7] = 0f
            mm[8] = (p0 * s + p8 * c) * sz; mm[9] = (p1 * s + p9 * c) * sz; mm[10] = (p2 * s + p10 * c) * sz; mm[11] = 0f
            mm[12] = p0 * lx + parent[4] * ly + p8 * lz + parent[12]
            mm[13] = p1 * lx + parent[5] * ly + p9 * lz + parent[13]
            mm[14] = p2 * lx + parent[6] * ly + p10 * lz + parent[14]
            mm[15] = 1f
        } else {
            System.arraycopy(parent, 0, mm, 0, 16)
            if (lx != 0f || ly != 0f || lz != 0f) Matrix.translateM(mm, 0, lx, ly, lz)
            if (ry != 0f) Matrix.rotateM(mm, 0, ry, 0f, 1f, 0f)
            if (rx != 0f) Matrix.rotateM(mm, 0, rx, 1f, 0f, 0f)
            if (rz != 0f) Matrix.rotateM(mm, 0, rz, 0f, 0f, 1f)
            Matrix.scaleM(mm, 0, sx, sy, sz)
        }
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, mm, 0)

        if (uMvpLoc >= 0) GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        if (uModelLoc >= 0) GLES20.glUniformMatrix4fv(uModelLoc, 1, false, mm, 0)
        setTintAndMat(color.red, color.green, color.blue, alpha, mat)
        drawMesh(mesh)
    }

    private fun drawPoliceCruiser3D(x: Float, z: Float, time: Float, yawDeg: Float = 90f) {
        textures.bind(TexSlot.METAL_PANEL)
        pushRoot(x, 0f, z, yawDeg = yawDeg)
        // Sculpted navy interceptor chassis, crisp white police door panels & framed tinted cabin
        drawLocalMesh(unitCarChassis, 0f, 0.50f, 0.05f, 1.88f, 0.64f, 4.10f, Color(0xFF102442), mat = -1f)
        drawLocalMesh(unitCube, 0f, 0.50f, -0.02f, 1.89f, 0.36f, 1.56f, Color(0xFFF4F7FA), mat = MatId.CLEARCOAT)
        drawLocalMesh(unitCarCabin, 0f, 0.98f, -0.10f, 1.56f, 0.54f, 1.98f, Color(0xFF142B4F), mat = -1f)
        // Headlights & Taillights
        textures.bind(TexSlot.WHITE)
        drawLocalMesh(unitCube, -0.62f, 0.52f, 2.11f, 0.30f, 0.13f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0.62f, 0.52f, 2.11f, 0.30f, 0.13f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, -0.62f, 0.54f, -2.01f, 0.30f, 0.11f, 0.05f, Color(0xFFFF2A2A), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0.62f, 0.54f, -2.01f, 0.30f, 0.11f, 0.05f, Color(0xFFFF2A2A), mat = MatId.EMISSIVE)
        // Four treaded tires + multi-spoke alloy rims
        for (i in 0 until 4) {
            val wx = CRUISER_WHEEL_X[i]
            val wz = CRUISER_WHEEL_Z[i]
            drawSpinningWheel3D(wx, 0.28f, wz, 0.56f, 0.22f, 0.34f, Color(0xFFCFD8DC), 0f, 0f, highDetail = true)
        }
        // Flashing Red & Blue Siren Lightbar
        val flashRed = ((time * 5.2f).toInt() % 2) == 0
        drawLocalMesh(unitCube, 0f, 1.21f, -0.10f, 1.15f, 0.07f, 0.26f, Color(0xFF1E242B))
        drawLocalMesh(
            unitCube, -0.28f, 1.26f, -0.10f, 0.48f, 0.09f, 0.22f,
            if (flashRed) Color(0xFFFF2A2A) else Color(0xFF541414),
            mat = if (flashRed) MatId.EMISSIVE else MatId.STANDARD
        )
        drawLocalMesh(
            unitCube, 0.28f, 1.26f, -0.10f, 0.48f, 0.09f, 0.22f,
            if (!flashRed) Color(0xFF2979FF) else Color(0xFF12264A),
            mat = if (!flashRed) MatId.EMISSIVE else MatId.STANDARD
        )
        // Warm headlights
        drawLocalMesh(unitCube, -0.62f, 0.48f, 2.06f, 0.32f, 0.16f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0.62f, 0.48f, 2.06f, 0.32f, 0.16f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
        pop()
    }

    private fun drawBankVaultLandmark3D(x: Float, z: Float, time: Float) {
        textures.bind(TexSlot.BRICK)
        drawPrimitive(unitCube, x, 2.3f, z - 1.8f, 6.4f, 4.6f, 4.2f, Color(0xFFE6E1D6), mat = MatId.MASONRY)
        textures.bind(TexSlot.WHITE)
        // Grand Bank Columns & Pediment
        drawPrimitive(unitCube, x, 4.85f, z - 1.5f, 6.9f, 0.55f, 4.8f, Color(0xFFD0C9BA))
        drawPrimitive(unitCylinder, x - 2.3f, 2.3f, z + 0.55f, 0.42f, 4.4f, 0.42f, Color(0xFFF5F2EB))
        drawPrimitive(unitCylinder, x - 0.9f, 2.3f, z + 0.55f, 0.42f, 4.4f, 0.42f, Color(0xFFF5F2EB))
        drawPrimitive(unitCylinder, x + 0.9f, 2.3f, z + 0.55f, 0.42f, 4.4f, 0.42f, Color(0xFFF5F2EB))
        drawPrimitive(unitCylinder, x + 2.3f, 2.3f, z + 0.55f, 0.42f, 4.4f, 0.42f, Color(0xFFF5F2EB))
        // Steel Vault Door & Glowing Gold Emblem
        drawPrimitive(unitCylinder, x, 1.55f, z + 0.35f, 1.65f, 0.25f, 1.65f, Color(0xFF455A64), rotX = 90f)
        drawPrimitive(unitCube, x, 4.9f, z + 0.92f, 3.8f, 0.45f, 0.14f, Color(0xFF102A43))
        drawPrimitive(unitCube, x, 4.9f, z + 1.01f, 3.2f, 0.14f, 0.05f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
        val orbY = 5.65f + sin(time * 2.8f) * 0.12f
        drawPrimitive(unitSphere, x, orbY, z + 0.6f, 0.44f, 0.44f, 0.44f, Color(0xFFFFCA28), mat = MatId.EMISSIVE)
    }

    private fun drawTradePortLandmark3D(x: Float, z: Float, time: Float, waveAmpMul: Float = 1f) {
        textures.bind(TexSlot.WHITE)
        // Port Terminal Office + Stacked Cargo Containers
        drawPrimitive(unitCube, x - 1.8f, 1.45f, z, 3.0f, 2.9f, 2.4f, Color(0xFF1565C0))
        drawPrimitive(unitCube, x - 1.8f, 2.95f, z, 3.3f, 0.22f, 2.7f, Color(0xFF0D47A1))
        drawPrimitive(unitCube, x - 1.8f, 1.6f, z - 1.24f, 2.1f, 0.72f, 0.06f, Color(0xFF81D4FA), mat = MatId.EMISSIVE)
        // Colorful Shipping Containers
        drawPrimitive(unitCube, x + 1.4f, 0.68f, z + 0.2f, 2.6f, 1.35f, 1.4f, Color(0xFFD84315))
        drawPrimitive(unitCube, x + 1.6f, 0.68f, z + 1.8f, 2.6f, 1.35f, 1.4f, Color(0xFF00897B))
        drawPrimitive(unitCube, x + 1.5f, 2.02f, z + 0.9f, 2.5f, 1.32f, 1.4f, Color(0xFFFFB300))
        // Tall Harbor Gantry Crane
        drawPrimitive(unitCube, x + 2.6f, 3.4f, z + 2.4f, 0.36f, 6.8f, 0.36f, Color(0xFFE65100))
        drawPrimitive(unitCube, x + 2.6f, 6.6f, z + 4.4f, 0.38f, 0.38f, 5.4f, Color(0xFFFF9800))
        // Bobbing International Container Ship offshore (z + 6.4)
        val bob = -0.10f + sin(time * 1.4f) * 0.06f * waveAmpMul
        val roll = sin(time * 1.1f) * 2.2f * waveAmpMul
        pushRoot(x + 0.5f, bob, z + 6.4f, yawDeg = 90f, rollDeg = roll)
        drawLocalMesh(unitCube, 0f, 0.45f, 0f, 2.6f, 1.2f, 7.6f, Color(0xFF1F2D3A))
        drawLocalMesh(unitCube, 0f, -0.05f, 0f, 2.4f, 0.35f, 7.2f, Color(0xFFC62828))
        drawLocalMesh(unitCube, 0f, 1.55f, -2.4f, 2.1f, 1.4f, 1.4f, Color(0xFFF5F5F5))
        drawLocalMesh(unitCube, 0f, 1.32f, 0.4f, 1.8f, 0.85f, 1.8f, Color(0xFF0288D1))
        drawLocalMesh(unitCube, 0f, 1.32f, 2.3f, 1.8f, 0.85f, 1.6f, Color(0xFF2E7D32))
        pop()
    }

    private fun drawHelipadLandmark3D(x: Float, z: Float, time: Float) {
        textures.bind(TexSlot.WHITE)
        // Concrete Helipad & Yellow/Cyan Markings + H Symbol
        drawPrimitive(unitCylinder, x, 0.05f, z + 0.4f, 6.4f, 0.10f, 6.4f, Color(0xFF37474F))
        drawPrimitive(unitCylinder, x, 0.11f, z + 0.4f, 5.2f, 0.03f, 5.2f, Color(0xFF455A64))
        drawPrimitive(unitCube, x - 0.85f, 0.13f, z + 0.4f, 0.45f, 0.03f, 2.5f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
        drawPrimitive(unitCube, x + 0.85f, 0.13f, z + 0.4f, 0.45f, 0.03f, 2.5f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
        drawPrimitive(unitCube, x, 0.13f, z + 0.4f, 1.8f, 0.03f, 0.45f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
        // Rotating Runway Corner Beacons
        val beaconPulse = if (((time * 3.5f).toInt() % 2) == 0) Color(0xFF00E5FF) else Color(0xFFFFAB00)
        drawPrimitive(unitSphereLow, x - 3.0f, 0.25f, z - 2.6f, 0.22f, 0.22f, 0.22f, beaconPulse, mat = MatId.EMISSIVE)
        drawPrimitive(unitSphereLow, x + 3.0f, 0.25f, z - 2.6f, 0.22f, 0.22f, 0.22f, beaconPulse, mat = MatId.EMISSIVE)
        drawPrimitive(unitSphereLow, x - 3.0f, 0.25f, z + 3.4f, 0.22f, 0.22f, 0.22f, beaconPulse, mat = MatId.EMISSIVE)
        drawPrimitive(unitSphereLow, x + 3.0f, 0.25f, z + 3.4f, 0.22f, 0.22f, 0.22f, beaconPulse, mat = MatId.EMISSIVE)
        // Mini Air Traffic Control Tower beside the pad + Rotating Roof Radar Array
        drawPrimitive(unitCube, x - 4.2f, 2.6f, z + 0.2f, 1.3f, 5.2f, 1.3f, Color(0xFFECEFF1))
        drawPrimitive(unitCube, x - 4.2f, 5.5f, z + 0.2f, 2.2f, 1.1f, 2.2f, Color(0xFF263238))
        drawPrimitive(unitCube, x - 4.2f, 5.5f, z + 0.2f, 2.3f, 0.65f, 2.3f, Color(0xFF4DD0E1), mat = MatId.EMISSIVE)
        val radarYaw = time * 110f
        drawPrimitive(unitCylinderLow, x - 4.2f, 6.22f, z + 0.2f, 0.14f, 0.36f, 0.14f, Color(0xFF455A64))
        drawPrimitive(unitCube, x - 4.2f, 6.42f, z + 0.2f, 1.45f, 0.14f, 0.22f, Color(0xFFB0BEC5), rotY = radarYaw)
        drawPrimitive(unitSphereLow, x - 4.2f, 6.56f, z + 0.2f, 0.16f, 0.16f, 0.16f, Color(0xFFFF3D00), mat = MatId.EMISSIVE)
        // Showcase Helicopter & Jet parked by runway
        drawVehicle3D(VehicleType.ROBINSON_HELI, x + 0.2f, 0.12f, z + 0.6f, yawDeg = 145f, time = time)
    }

    private fun drawSkyDepartureGate3D(x: Float, y: Float, z: Float, time: Float) {
        textures.bind(TexSlot.WHITE)
        val pulse = 1.0f + sin(time * 3.8f) * 0.06f
        val spin = time * 26f
        pushRoot(x, y, z, yawDeg = spin)
        drawLocalMesh(unitCube, -3.4f * pulse, 0f, 0f, 0.36f, 5.4f, 0.36f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 3.4f * pulse, 0f, 0f, 0.36f, 5.4f, 0.36f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0f, 2.7f * pulse, 0f, 7.1f, 0.36f, 0.36f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0f, -2.7f * pulse, 0f, 7.1f, 0.36f, 0.36f, Color(0xFF26D07C), mat = MatId.EMISSIVE)
        pop()
    }

    private fun drawPalaceDynamics3D(state: WorldUiState, camX: Float, camZ: Float, detailSqScale: Float) {
        val t = state.simTimeSec
        val cityId = state.player.currentCityId
        val pal = CosmicAndNationCatalog.palaceForCity(cityId)
        val isGoverned = state.governedCountries.any { it.cityId == cityId }
        val high = isWithinDistSq(82f, -155f, camX, camZ, 680f * detailSqScale)

        textures.bind(TexSlot.WHITE)
        val orbCol = if (isGoverned) Color(0xFFFFD54F) else pal.bannerTint
        val beaconY = 14.4f + sin(t * 2.4f) * 0.25f
        drawPrimitive(unitSphereLow, 82.0f, beaconY, -154.0f, 0.72f, 0.72f, 0.72f, orbCol, mat = MatId.EMISSIVE)
        // Floating Crown / Raid Pedestal on Front Red Carpet
        drawPrimitive(unitCube, 82.0f, 0.45f, -151.8f, 1.4f, 0.90f, 0.90f, Color(0xFF1F2A38))
        drawPrimitive(unitCube, 82.0f, 1.08f + sin(t * 3.5f) * 0.08f, -151.8f, 0.42f, 0.42f, 0.42f, if (isGoverned) Color(0xFF26D07C) else Color(0xFFFFD54F), rotY = t * 55f, mat = MatId.EMISSIVE)

        // Two Articulated Palace Guards flanking the Portico Steps
        val guardCoat = if (isGoverned) Color(0xFF1B5E20) else Color(0xFF1A237E)
        drawArticulatedPerson3D(
            x = 78.8f, z = -153.8f, facingYawDeg = 180f, walkSpeed = 0f,
            shirtColor = guardCoat, pantsColor = Color(0xFF14181F), hairColor = Color(0xFF212121),
            isThief = false, hasCarryBag = false, hasApron = false, time = t,
            phaseOffset = 0.4f, hasCap = true, isPolice = true, highDetail = high
        )
        drawArticulatedPerson3D(
            x = 85.2f, z = -153.8f, facingYawDeg = 180f, walkSpeed = 0f,
            shirtColor = guardCoat, pantsColor = Color(0xFF14181F), hairColor = Color(0xFF3E2723),
            isThief = false, hasCarryBag = false, hasApron = false, time = t,
            phaseOffset = 1.9f, hasCap = true, isPolice = true, highDetail = high
        )
    }

    private fun drawWeddingScene3D(state: WorldUiState, camX: Float, camZ: Float, detailSqScale: Float) {
        val t = state.simTimeSec
        val activeRaid = state.activeWeddingRaid
        val chestLooted = activeRaid?.chestLootCollected == true
        val high = isWithinDistSq(-61.5f, -223f, camX, camZ, 780f * detailSqScale)

        textures.bind(TexSlot.WHITE)
        // Festive Disco & Confetti String Glow (Flashes red/magenta during active Wedding Raid!)
        val partyCol = if (activeRaid != null) {
            if (((t * 7f).toInt() % 2) == 0) Color(0xFFFF1744) else Color(0xFFFFD54F)
        } else {
            if (((t * 2f).toInt() % 2) == 0) Color(0xFFFF80AB) else Color(0xFF00E5FF)
        }
        for (lx in listOf(-72f, -66f, -57f, -51f)) {
            drawPrimitive(unitSphereLow, lx, 4.4f + sin(t * 3f + lx) * 0.15f, -222f, 0.34f, 0.34f, 0.34f, partyCol, mat = MatId.EMISSIVE)
        }

        // Golden Takı Sandığı (Wedding Gift Chest) in front of the Wedding Arch (-61.5, -226.8)
        if (!chestLooted) {
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCube, -61.5f, 0.42f, -226.8f, 1.35f, 0.72f, 0.85f, Color(0xFF5D4037), mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCube, -61.5f, 0.82f, -226.8f, 1.40f, 0.16f, 0.90f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
            drawPrimitive(unitCube, -61.5f, 1.38f + sin(t * 4.2f) * 0.12f, -226.8f, 0.32f, 0.32f, 0.32f, Color(0xFFFF4081), rotY = t * 80f, mat = MatId.EMISSIVE)
        }

        // Articulated Groom / Patron İso & Bride under Floral Arch (-62.6 & -60.4, Z=-232.2)
        val panicDance = if (activeRaid != null) 1.5f else 0.3f
        drawArticulatedPerson3D(
            x = -62.5f, z = -232.0f, facingYawDeg = 175f, walkSpeed = panicDance,
            shirtColor = Color(0xFF1A1D24), pantsColor = Color(0xFF111318), hairColor = Color(0xFF212121),
            isThief = false, hasCarryBag = false, hasApron = false, time = t,
            phaseOffset = 0.2f, hasGlasses = true, highDetail = high
        )
        drawArticulatedPerson3D(
            x = -60.5f, z = -232.0f, facingYawDeg = 185f, walkSpeed = panicDance,
            shirtColor = Color(0xFFFDFBF7), pantsColor = Color(0xFFFFF8FB), hairColor = Color(0xFF5D4037),
            isThief = false, hasCarryBag = false, hasApron = false, time = t,
            phaseOffset = 1.4f, hairStyle = 1, highDetail = high
        )
        // DJ on Stage (-75.5, -222.0)
        drawArticulatedPerson3D(
            x = -75.5f, z = -222.0f, facingYawDeg = 90f, walkSpeed = 1.2f,
            shirtColor = Color(0xFF7C4DFF), pantsColor = Color(0xFF1A237E), hairColor = Color(0xFF1B1B1B),
            isThief = false, hasCarryBag = false, hasApron = false, time = t,
            phaseOffset = 2.1f, hasCap = true, highDetail = high, baseY = 0.85f
        )
        // Dancing Guests & Guards
        drawArticulatedPerson3D(
            x = -66.5f, z = -219.5f, facingYawDeg = 45f, walkSpeed = 1.1f,
            shirtColor = Color(0xFFE91E63), pantsColor = Color(0xFF37474F), hairColor = Color(0xFF4E342E),
            isThief = false, hasCarryBag = false, hasApron = false, time = t,
            phaseOffset = 0.8f, highDetail = high
        )
        drawArticulatedPerson3D(
            x = -56.2f, z = -218.0f, facingYawDeg = -40f, walkSpeed = 1.1f,
            shirtColor = Color(0xFF00ACC1), pantsColor = Color(0xFF263238), hairColor = Color(0xFF212121),
            isThief = false, hasCarryBag = false, hasApron = false, time = t,
            phaseOffset = 2.8f, highDetail = high
        )
        drawArticulatedPerson3D(
            x = -64.5f, z = -205.5f, facingYawDeg = 180f, walkSpeed = if (activeRaid != null) 1.4f else 0f,
            shirtColor = Color(0xFF11141B), pantsColor = Color(0xFF11141B), hairColor = Color(0xFF1C1C1C),
            isThief = false, hasCarryBag = false, hasApron = false, time = t,
            phaseOffset = 0.5f, hasGlasses = true, highDetail = high
        )
    }

    private fun drawInterworldPortal3D(state: WorldUiState, camX: Float, camZ: Float) {
        val t = state.simTimeSec
        val px = 135.0f
        val pz = 25.0f
        textures.bind(TexSlot.WHITE)
        // Spinning Twin Concentric Stargate Rings
        pushRoot(px, 4.3f, pz, yawDeg = t * 48f)
        drawLocalMesh(unitCube, -3.2f, 0f, 0f, 0.34f, 4.8f, 0.34f, Color(0xFF00F5D4), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 3.2f, 0f, 0f, 0.34f, 4.8f, 0.34f, Color(0xFF00F5D4), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0f, 2.4f, 0f, 6.7f, 0.34f, 0.34f, Color(0xFFCE93D8), mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0f, -2.4f, 0f, 6.7f, 0.34f, 0.34f, Color(0xFFCE93D8), mat = MatId.EMISSIVE)
        pop()
        // Pulsing Quantum Portal Core Sphere
        val pulse = 1.65f + sin(t * 3.8f) * 0.18f
        drawPrimitive(unitSphere, px, 4.3f, pz, pulse, pulse * 1.4f, 0.42f, Color(0xFF7C4DFF), rotY = -t * 35f, mat = MatId.EMISSIVE)
        // Docked Hovering Galactic Cargo UFO on East Pad (144.5, 29.0)
        val ufoHover = 1.1f + sin(t * 2.2f) * 0.22f
        drawVehicle3D(VehicleType.UFO_SAUCER, 144.5f, ufoHover, 28.5f, yawDeg = -35f, time = t, highDetail = isWithinDistSq(144.5f, 28.5f, camX, camZ, 400f))
    }

    private fun drawMoonBaseDynamics3D(state: WorldUiState, camX: Float, camZ: Float) {
        val t = state.simTimeSec
        textures.bind(TexSlot.WHITE)
        // Rotating Moon Crystals around the Lunar Mine & Crater Rim
        for (i in 0 until 4) {
            val cx = if (i % 2 == 0) 178f + i * 7f else 208f + i * 2.5f
            val cz = 68f + i * 9f
            val bob = 1.1f + sin(t * 3.0f + i) * 0.16f
            drawPrimitive(unitCone, cx, bob + 0.35f, cz, 0.55f, 0.75f, 0.55f, Color(0xFF00E5FF), rotY = t * 55f, mat = MatId.EMISSIVE)
            drawPrimitive(unitCone, cx, bob - 0.25f, cz, 0.55f, 0.65f, 0.55f, Color(0xFF80DEEA), rotX = 180f, rotY = -t * 55f, mat = MatId.EMISSIVE)
        }
        // Parked Lunar Rover on Pad (195, 68)
        drawVehicle3D(VehicleType.LUNAR_ROVER, 195f, 0.36f, 68f, yawDeg = 180f, time = t, highDetail = isWithinDistSq(195f, 68f, camX, camZ, 420f))
    }

    private fun drawTreasureIslandDynamics3D(state: WorldUiState, camX: Float, camZ: Float) {
        val t = state.simTimeSec
        // Sparkling Treasure Chests on the Cove & Wrecked Galleon Deck
        val xs = TREASURE_CHEST_X
        val zs = TREASURE_CHEST_Z
        for (i in xs.indices) {
            val tx = xs[i]
            val tz = zs[i]
            val baseY = if (i == 2) 2.25f else 0.42f
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCube, tx, baseY, tz, 1.15f, 0.62f, 0.72f, Color(0xFF5D4037), mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCube, tx, baseY + 0.34f, tz, 1.20f, 0.14f, 0.76f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
            drawPrimitive(unitSphereLow, tx, baseY + 1.05f + sin(t * 3.8f + i) * 0.12f, tz, 0.34f, 0.34f, 0.34f, Color(0xFFFFCA28), mat = MatId.EMISSIVE)
        }
        // Moored Pirate Galleon outside North Jetty
        drawVehicle3D(VehicleType.PIRATE_GALLEON, 85f, -0.18f + sin(t * 1.6f) * 0.06f, 162f, yawDeg = 90f, time = t, highDetail = isWithinDistSq(85f, 162f, camX, camZ, 500f))
    }

    private fun drawAquaZooDynamics3D(state: WorldUiState, camX: Float, camZ: Float, detailSqScale: Float) {
        val t = state.simTimeSec
        textures.bind(TexSlot.WHITE)
        // Ticket Booth Glowing Beacon at Entrance (-125, 16)
        drawPrimitive(unitCylinderLow, -125f, 0.25f, 16.0f, 1.8f, 0.08f, 1.8f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
        drawPrimitive(unitSphereLow, -125f, 2.2f + sin(t * 3.2f) * 0.12f, 16.0f, 0.42f, 0.42f, 0.42f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
        // Orbiting Sculpted 3D Reef Sharks & Manta Rays inside Central Marine Pool (-125, 31)
        val count = if (isWithinDistSq(-125f, 31f, camX, camZ, 900f * detailSqScale)) 4 else 2
        textures.bind(TexSlot.SCALES)
        for (i in 0 until count) {
            val ang = t * (0.55f + i * 0.12f) + i * 1.57f
            val rx = 8.2f - i * 1.3f
            val rz = 4.5f - i * 0.5f
            val sx = -125f + cos(ang) * rx
            val sz = 31f + sin(ang) * rz
            val vx = -sin(ang) * rx
            val vz = cos(ang) * rz
            val yaw = Math.toDegrees(atan2(-vz.toDouble(), vx.toDouble())).toFloat()
            val finCol = if (i % 2 == 0) Color(0xFF455A64) else Color(0xFF00ACC1)
            pushRoot(sx, 0.72f, sz, yawDeg = yaw)
            if (i % 2 == 0) {
                drawLocalMesh(unitSharkMesh, 0f, 0f, 0f, 2.05f, 0.56f, 0.62f, finCol, ry = sin(t * 7f + i) * 5f, mat = -1f)
            } else {
                drawLocalMesh(unitMantaMesh, 0f, 0f, 0f, 1.55f, 0.28f, 1.85f, finCol, rx = sin(t * 4.5f + i) * 6f, mat = -1f)
            }
            pop()
        }
    }

    private fun drawLuxuryVillaDynamics3D(state: WorldUiState, camX: Float, camZ: Float) {
        val t = state.simTimeSec
        val upgrades = state.ownedVillaUpgrades
        textures.bind(TexSlot.WHITE)
        // Swimming Pool sparkling turquoise water when villa_pool owned (or default base pool slab)
        val poolCol = if ("villa_pool" in upgrades) Color(0xFF00E5FF) else Color(0xFF26A69A)
        drawPrimitive(unitCube, -60f, 0.44f, 31f, 9.6f, 0.16f, 13.4f, poolCol, mat = if ("villa_pool" in upgrades) MatId.WATER else MatId.STANDARD)
        if ("villa_shark_wall" in upgrades) {
            drawPrimitive(unitCube, -67.8f, 2.2f, 30f, 0.25f, 3.2f, 9.0f, Color(0xFF00BCD4), mat = MatId.EMISSIVE)
        }
        if ("villa_helipad" in upgrades) {
            drawPrimitive(unitCylinderLow, -78f, 7.36f, 29.5f, 7.2f, 0.12f, 7.2f, Color(0xFF263238))
            drawPrimitive(unitCylinderLow, -78f, 7.43f, 29.5f, 5.4f, 0.04f, 5.4f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
        }
        if ("villa_solar_spire" in upgrades) {
            drawPrimitive(unitCylinderLow, -86f, 9.0f, 35f, 0.42f, 3.8f, 0.42f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
        }
        // Ownership or Buy Portal Beacon at Villa Gate (-72, 16)
        val gateCol = if (state.villaOwned) Color(0xFF26D07C) else Color(0xFFFFCA28)
        drawPrimitive(unitCylinderLow, -72f, 0.24f, 16.2f, 1.8f, 0.08f, 1.8f, gateCol, mat = MatId.EMISSIVE)
        drawPrimitive(unitCube, -72f, 1.65f + sin(t * 3f) * 0.12f, 16.2f, 0.42f, 0.42f, 0.42f, gateCol, rotY = t * 55f, mat = MatId.EMISSIVE)
        // Optional docked Jet Ski by Villa East Deck
        if (state.villaOwned && isWithinDistSq(-52f, 32f, camX, camZ, 900f)) {
            drawVehicle3D(VehicleType.JET_SKI, -49.5f, -0.14f + sin(t * 2f) * 0.04f, 30f, yawDeg = 0f, time = t, highDetail = false)
        }
    }

    private fun drawEmpireBillboards3D(
        state: WorldUiState,
        camX: Float,
        camZ: Float,
        lookX: Float,
        lookZ: Float,
        drawScale: Float
    ) {
        val flag = EmpireAndAdventureCatalog.flagById(state.empireFlagId)
        val t = state.simTimeSec
        val placements = EmpireAndAdventureCatalog.billboardPlacements
        for (i in placements.indices) {
            val bp = placements[i]
            if (bp.id !in state.ownedBillboards) continue
            if (!isVisible(bp.worldX, bp.worldZ, 3.0f, camX, camZ, lookX, lookZ, 78f * drawScale)) continue
            textures.bind(TexSlot.WHITE)
            pushRoot(bp.worldX, 0f, bp.worldZ, yawDeg = bp.yawDeg)
            drawLocalMesh(unitCylinderLow, 0f, 2.4f, 0f, 0.34f, 4.8f, 0.34f, Color(0xFF263238))
            drawLocalMesh(unitCube, 0f, 5.2f, 0f, 4.6f, 2.2f, 0.24f, Color(0xFF101820))
            drawLocalMesh(unitCube, 0f, 5.2f, 0.14f, 4.2f, 1.8f, 0.04f, flag.primaryColor, mat = MatId.EMISSIVE)
            drawLocalMesh(unitCube, 0f, 4.55f, 0.16f, 3.8f, 0.28f, 0.05f, flag.secondaryColor, mat = MatId.EMISSIVE)
            drawLocalMesh(unitSphereLow, 0f, 6.6f + sin(t * 2.8f + i) * 0.08f, 0f, 0.36f, 0.36f, 0.36f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
            pop()
        }
    }

    private fun drawActiveCompanion3D(
        comp: MythicCompanionDef,
        camX: Float,
        camY: Float,
        camZ: Float,
        lookX: Float,
        lookZ: Float,
        rightX: Float,
        rightZ: Float,
        yawDeg: Float,
        time: Float,
        isThirdPerson: Boolean,
        playerX: Float,
        playerY: Float,
        playerZ: Float
    ) {
        val bob = sin(time * 4.4f) * 0.08f
        val flap = sin(time * 9.5f) * 26f
        val cx: Float
        val cy: Float
        val cz: Float
        if (isThirdPerson) {
            cx = playerX - rightX * 1.45f
            cy = playerY + 0.95f + bob
            cz = playerZ - rightZ * 1.45f
        } else {
            cx = camX + lookX * 1.25f - rightX * 0.56f
            cy = camY - 0.14f + bob
            cz = camZ + lookZ * 1.25f - rightZ * 0.56f
        }
        pushRoot(cx, cy, cz, yawDeg = 180f - yawDeg)
        when {
            comp.id == "comp_crystal_jelly" -> {
                val pulse = 1f + sin(time * 5.2f) * 0.10f
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCrystalJelly, 0f, 0f, 0f, 0.34f * pulse, 0.38f, 0.34f * pulse, comp.primaryColor, alpha = 0.88f, mat = -1f)
            }
            comp.id.contains("dragon") -> {
                textures.bind(TexSlot.SCALES)
                drawLocalMesh(unitDragonBody, 0f, 0f, 0f, 0.44f, 0.40f, 0.52f, comp.primaryColor, mat = -1f)
                drawLocalMesh(unitBirdWing, 0.16f, 0.06f, 0f, 0.34f, 0.05f, 0.22f, comp.accentColor, ry = -90f, rz = flap, mat = MatId.CLEARCOAT)
                drawLocalMesh(unitBirdWing, -0.16f, 0.06f, 0f, 0.34f, 0.05f, 0.22f, comp.accentColor, ry = 90f, rz = -flap, mat = MatId.CLEARCOAT)
            }
            comp.id.contains("seahorse") -> {
                textures.bind(TexSlot.SCALES)
                pushChild(0f, 0f, 0f, ry = -90f)
                drawLocalMesh(unitSeahorseMesh, 0f, 0f, 0f, 0.24f, 0.34f, 0.20f, comp.primaryColor, mat = -1f)
                pop()
            }
            else -> {
                textures.bind(TexSlot.FEATHER)
                pushChild(0f, 0f, 0f, ry = -90f)
                drawLocalMesh(unitBirdBody, 0f, 0f, 0f, 0.34f, 0.20f, 0.20f, comp.primaryColor, mat = MatId.SKIN_ORGANIC)
                drawLocalMesh(unitBirdHead, 0.14f, 0.09f, 0f, 0.15f, 0.15f, 0.14f, comp.accentColor, mat = MatId.SKIN_ORGANIC)
                drawLocalMesh(unitHookBeak, 0.22f, 0.08f, 0f, 0.08f, 0.08f, 0.06f, Color(0xFFF5A623))
                drawLocalMesh(unitTailFin, -0.18f, -0.02f, 0f, 0.18f, 0.06f, 0.12f, comp.accentColor, mat = MatId.SKIN_ORGANIC)
                pushChild(0.04f, 0.04f, 0.09f, rx = flap, ry = -16f)
                drawLocalMesh(unitBirdWing, 0f, 0f, 0f, 0.22f, 0.10f, 0.32f, comp.accentColor, mat = MatId.SKIN_ORGANIC)
                pop()
                pushChild(0.04f, 0.04f, -0.09f, rx = 180f - flap, ry = 16f)
                drawLocalMesh(unitBirdWing, 0f, 0f, 0f, 0.22f, 0.10f, 0.32f, comp.accentColor, mat = MatId.SKIN_ORGANIC)
                pop()
                pop()
            }
        }
        pop()
    }

    private fun drawAirportBoardingMarker3D(x: Float, z: Float, time: Float) {
        textures.bind(TexSlot.WHITE)
        drawPrimitive(unitCylinder, x, 0.08f, z, 3.6f, 0.06f, 3.6f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
        drawPrimitive(unitSphereLow, x, 1.9f + sin(time * 3.2f) * 0.14f, z, 0.55f, 0.55f, 0.55f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
    }

    private fun drawChainBranch3D(
        def: com.example.game.model.ChainBranchDef,
        state: com.example.game.model.ChainBranchState?,
        time: Float,
        highDetail: Boolean = true
    ) {
        val x = def.worldX
        val z = def.worldZ
        val isOwned = state != null
        val theme = state?.interiorTheme ?: "Klasik"
        val accent = Color(def.accentHex)
        val wallColor = when {
            !isOwned -> Color(0xFFDCE4EC)
            theme == "Deniz Mercanı" -> Color(0xFFE3F7FA)
            theme == "Altın Saray" -> Color(0xFFFFF8E6)
            theme == "Botanik" -> Color(0xFFEAF7EE)
            else -> Color(0xFFFDFBF7)
        }
        val rugColor = when (theme) {
            "Deniz Mercanı" -> Color(0xFF00838F)
            "Altın Saray" -> Color(0xFF8E2434)
            "Botanik" -> Color(0xFF2E7D32)
            else -> Color(0xFF5D4037)
        }
        // Walk-in Floor Slab (exact alignment with WorldViewModel branch collision shell)
        textures.bind(TexSlot.WOOD)
        drawPrimitive(unitCube, x, 0.03f, z - 2.15f, 5.8f, 0.06f, 4.4f, Color(0xFFCCA882), mat = MatId.WOOD)
        // Left, Right & Back Perimeter Walls + Front Wings leaving open center doorway [-1.05..+1.05]
        textures.bind(TexSlot.PLASTER)
        drawPrimitive(unitCube, x - 2.80f, 2.0f, z - 2.15f, 0.45f, 4.0f, 4.6f, wallColor, mat = MatId.MASONRY)
        drawPrimitive(unitCube, x + 2.80f, 2.0f, z - 2.15f, 0.45f, 4.0f, 4.6f, wallColor, mat = MatId.MASONRY)
        drawPrimitive(unitCube, x, 2.0f, z - 4.20f, 6.05f, 4.0f, 0.45f, wallColor, mat = MatId.MASONRY)
        drawPrimitive(unitCube, x - 2.05f, 2.0f, z - 0.20f, 2.0f, 4.0f, 0.50f, wallColor, mat = MatId.MASONRY)
        drawPrimitive(unitCube, x + 2.05f, 2.0f, z - 0.20f, 2.0f, 4.0f, 0.50f, wallColor, mat = MatId.MASONRY)
        drawPrimitive(unitCube, x, 3.35f, z - 0.20f, 2.2f, 1.3f, 0.52f, wallColor, mat = MatId.MASONRY)
        // Roof, Storefront Signboard Canopy & Showcase Windows
        textures.bind(TexSlot.WHITE)
        drawPrimitive(unitCube, x, 4.18f, z - 2.15f, 6.3f, 0.36f, 4.9f, accent)
        drawPrimitive(unitCube, x, 2.95f, z + 0.45f, 5.2f, 0.20f, 1.1f, accent)
        drawPrimitive(unitCube, x - 2.05f, 1.65f, z + 0.08f, 1.35f, 1.55f, 0.06f, if (isOwned) Color(0xFFFFECA6) else Color(0xFF81D4FA), mat = MatId.EMISSIVE)
        drawPrimitive(unitCube, x + 2.05f, 1.65f, z + 0.08f, 1.35f, 1.55f, 0.06f, if (isOwned) Color(0xFFFFECA6) else Color(0xFF81D4FA), mat = MatId.EMISSIVE)
        // Center Branch Carpet & Checkout Counter
        drawPrimitive(unitCube, x, 0.07f, z - 1.75f, 2.4f, 0.02f, 1.7f, rugColor)
        textures.bind(TexSlot.WOOD)
        drawPrimitive(unitCube, x, 0.55f, z - 3.15f, 2.6f, 1.1f, 0.72f, Color(0xFF8D5B3A), mat = MatId.WOOD)
        textures.bind(TexSlot.WHITE)
        drawPrimitive(unitCube, x + 0.55f, 1.24f, z - 3.15f, 0.42f, 0.28f, 0.24f, Color(0xFF263238))
        drawPrimitive(unitCube, x + 0.55f, 1.28f, z - 3.01f, 0.34f, 0.18f, 0.03f, Color(0xFF4DD0E1), mat = MatId.EMISSIVE)
        if (highDetail) {
            // Left Showcase Aquarium
            drawPrimitive(unitCube, x - 1.95f, 0.42f, z - 1.90f, 1.15f, 0.84f, 0.78f, Color(0xFF3E2723), mat = MatId.WOOD)
            drawPrimitive(unitCube, x - 1.95f, 1.24f, z - 1.90f, 1.05f, 0.78f, 0.68f, Color(0xFF29B6F6), mat = MatId.EMISSIVE)
            val swimOff = sin(time * 2.2f) * 0.25f
            textures.bind(TexSlot.SCALES)
            drawPrimitive(unitFishBody, x - 1.95f + swimOff, 1.25f, z - 1.90f, 0.24f, 0.14f, 0.10f, Color(0xFFFF7043), mat = MatId.SKIN_ORGANIC)
            // Right Showcase Bird Cage
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCylinderLow, x + 1.95f, 0.46f, z - 1.90f, 0.72f, 0.92f, 0.72f, Color(0xFF455A64))
            drawPrimitive(unitCylinderLow, x + 1.95f, 1.38f, z - 1.90f, 0.82f, 0.96f, 0.82f, Color(0xFFFFD54F), alpha = 0.6f)
            val bobBird = sin(time * 3.8f) * 0.05f
            textures.bind(TexSlot.FEATHER)
            drawPrimitive(unitBirdBody, x + 1.95f, 1.38f + bobBird, z - 1.90f, 0.26f, 0.18f, 0.18f, accent, mat = MatId.SKIN_ORGANIC)
            textures.bind(TexSlot.WHITE)
            // Ceiling Shop Lamp
            drawPrimitive(unitCube, x, 3.82f, z - 2.15f, 1.8f, 0.10f, 0.36f, Color(0xFFFFF8E1), mat = MatId.EMISSIVE)
            // Theme-Specific Interior Decoration
            when (theme) {
                "Deniz Mercanı" -> {
                    drawPrimitive(unitCube, x, 2.3f, z - 3.92f, 2.8f, 0.9f, 0.08f, Color(0xFF00ACC1), mat = MatId.EMISSIVE)
                    drawPrimitive(unitCylinderLow, x - 1.95f, 1.85f, z - 1.90f, 0.24f, 0.32f, 0.24f, Color(0xFFFF7043))
                }
                "Altın Saray" -> {
                    drawPrimitive(unitCylinderLow, x - 2.3f, 1.9f, z - 3.8f, 0.24f, 3.6f, 0.24f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
                    drawPrimitive(unitCylinderLow, x + 2.3f, 1.9f, z - 3.8f, 0.24f, 3.6f, 0.24f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
                }
                "Botanik" -> {
                    drawPrimitive(unitCylinderLow, x - 2.3f, 0.45f, z - 3.6f, 0.42f, 0.65f, 0.42f, Color(0xFF795548), mat = MatId.WOOD)
                    drawPrimitive(unitSphereLow, x - 2.3f, 1.10f, z - 3.6f, 0.56f, 0.72f, 0.56f, Color(0xFF2E7D32))
                    drawPrimitive(unitCylinderLow, x + 2.3f, 0.45f, z - 3.6f, 0.42f, 0.65f, 0.42f, Color(0xFF795548), mat = MatId.WOOD)
                    drawPrimitive(unitSphereLow, x + 2.3f, 1.10f, z - 3.6f, 0.56f, 0.72f, 0.56f, Color(0xFF43A047))
                }
            }
        }
        // Owned Branch Clerk NPC behind counter + Walking Caretaker Assistant if hired
        if (isOwned && highDetail) {
            drawArticulatedPerson3D(
                x = x,
                z = z - 3.68f,
                facingYawDeg = 0f,
                walkSpeed = 0f,
                shirtColor = accent,
                pantsColor = Color(0xFF263238),
                hairColor = Color(0xFF3E2723),
                isThief = false,
                hasCarryBag = false,
                hasApron = true,
                time = time,
                phaseOffset = x * 0.17f,
                highDetail = false
            )
            if (state != null && state.totalWorkerCount > 0) {
                val brCycle = (time * 0.72f + x * 0.13f) % 6f
                val brWalking = brCycle < 2.2f || (brCycle in 3.0f..5.2f)
                val offX = when {
                    brCycle < 2.2f -> -1.1f + brCycle
                    brCycle < 3.0f -> 1.1f
                    brCycle < 5.2f -> 1.1f - (brCycle - 3.0f)
                    else -> -1.1f
                }
                val brYaw = if (brCycle < 2.2f) 90f else if (brCycle < 3.0f) 0f else if (brCycle < 5.2f) -90f else 0f
                drawArticulatedPerson3D(
                    x = x + offX,
                    z = z - 1.85f,
                    facingYawDeg = brYaw,
                    walkSpeed = if (brWalking) 0.7f else 0f,
                    shirtColor = rugColor,
                    pantsColor = Color(0xFF263238),
                    hairColor = Color(0xFF2B201A),
                    isThief = false,
                    hasCarryBag = true,
                    hasApron = true,
                    time = time,
                    phaseOffset = x * 0.29f,
                    highDetail = false
                )
            }
        }
        // Front glowing doorway pad & tall roof ownership emblem
        val beaconCol = if (isOwned) Color(0xFF26D07C) else Color(0xFFFFB300)
        drawPrimitive(unitCylinder, x, 0.05f, z + 0.95f, 2.2f, 0.06f, 2.2f, beaconCol, mat = MatId.EMISSIVE)
        drawPrimitive(unitCylinder, x, 5.9f, z - 1.8f, 0.22f, 3.0f, 0.22f, beaconCol.copy(alpha = 0.72f), mat = MatId.EMISSIVE)
        val floatY = 5.25f + sin(time * 3.4f + x) * 0.16f
        drawPrimitive(unitCube, x, floatY, z - 1.8f, 0.68f, 0.68f, 0.68f, beaconCol, rotY = time * 55f, mat = MatId.EMISSIVE)
    }

    private fun drawUpstairsInteractiveLoftDecor3D(channel: Int, time: Float) {
        // 1. Smart TV Console & Animated Screen at (-5.5, 4.13, -2.1)
        textures.bind(TexSlot.WOOD)
        drawPrimitive(unitCube, -5.5f, 4.38f, -2.1f, 2.2f, 0.50f, 0.52f, Color(0xFF6D4C41), mat = MatId.WOOD)
        textures.bind(TexSlot.WHITE)
        drawPrimitive(unitCube, -5.5f, 5.10f, -2.1f, 1.86f, 1.02f, 0.08f, Color(0xFF1A1E24))
        val screenBg = when (channel % 4) {
            0 -> Color(0xFF006978)
            1 -> Color(0xFF2E7D32)
            2 -> Color(0xFF1565C0)
            else -> Color(0xFF37474F)
        }
        drawPrimitive(unitCube, -5.5f, 5.10f, -2.16f, 1.72f, 0.88f, 0.03f, screenBg, mat = MatId.EMISSIVE)
        // Animated channel content moving across the screen
        val animX = -5.5f + sin(time * 1.8f) * 0.55f
        val accentCol = when (channel % 4) {
            0 -> Color(0xFFFF8A65)
            1 -> Color(0xFFFFD54F)
            2 -> Color(0xFF4DD0E1)
            else -> Color(0xFF81C784)
        }
        drawPrimitive(unitSphereLow, animX, 5.12f + sin(time * 3.1f) * 0.12f, -2.19f, 0.22f, 0.16f, 0.04f, accentCol, mat = MatId.EMISSIVE)
        drawPrimitive(unitCube, -5.5f, 4.74f, -2.19f, 1.50f, 0.07f, 0.02f, Color(0xFFFFCA28), mat = MatId.EMISSIVE)

        // 2. Panoramic West-Wall Loft Aquarium at (-9.68, 4.13..5.92, -1.0)
        textures.bind(TexSlot.WOOD)
        drawPrimitive(unitCube, -9.66f, 4.55f, -1.0f, 0.62f, 0.84f, 2.8f, Color(0xFF4E342E), mat = MatId.WOOD)
        textures.bind(TexSlot.WHITE)
        drawPrimitive(unitCube, -9.66f, 5.42f, -1.0f, 0.52f, 0.92f, 2.68f, Color(0xFF0097A7), mat = MatId.EMISSIVE)
        drawPrimitive(unitCube, -9.66f, 5.92f, -1.0f, 0.58f, 0.08f, 2.74f, Color(0xFF263238))
        textures.bind(TexSlot.SCALES)
        for (fIdx in 0..2) {
            val fz = -1.0f + sin(time * (1.5f + fIdx * 0.4f) + fIdx * 2.1f) * 0.95f
            val fy = 5.20f + fIdx * 0.20f
            val fCol = if (fIdx == 0) Color(0xFFFF7043) else if (fIdx == 1) Color(0xFFFFCA28) else Color(0xFF80DEEA)
            drawPrimitive(unitFishBody, -9.55f, fy, fz, 0.20f, 0.11f, 0.08f, fCol, rotY = 90f, mat = MatId.SKIN_ORGANIC)
        }
    }

    private fun drawTrafficLight3D(x: Float, z: Float, phaseOffsetSec: Float, time: Float) {
        val sig = com.example.game.engine.WorldExpansionEngine.trafficLightSignal(time, phaseOffsetSec)
        textures.bind(TexSlot.WHITE)
        // Steel pole & cantilever overhang arm over road
        drawPrimitive(unitCylinderLow, x, 2.2f, z, 0.16f, 4.4f, 0.16f, Color(0xFF37474F))
        drawPrimitive(unitCube, x, 4.25f, z + 1.4f, 0.14f, 0.14f, 3.0f, Color(0xFF455A64))
        // Signal head housing + 3 light lenses
        drawPrimitive(unitCube, x, 4.10f, z + 2.6f, 0.36f, 0.96f, 0.34f, Color(0xFF1A1F24))
        val redCol = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.RED) Color(0xFFFF2A2A) else Color(0xFF3A1212)
        val yelCol = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.YELLOW) Color(0xFFFFCA28) else Color(0xFF3D3110)
        val grnCol = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.GREEN) Color(0xFF26E676) else Color(0xFF0E3820)
        drawPrimitive(unitSphereLow, x - 0.16f, 4.38f, z + 2.6f, 0.14f, 0.14f, 0.14f, redCol, mat = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.RED) MatId.EMISSIVE else MatId.STANDARD)
        drawPrimitive(unitSphereLow, x + 0.16f, 4.38f, z + 2.6f, 0.14f, 0.14f, 0.14f, redCol, mat = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.RED) MatId.EMISSIVE else MatId.STANDARD)
        drawPrimitive(unitSphereLow, x - 0.16f, 4.10f, z + 2.6f, 0.14f, 0.14f, 0.14f, yelCol, mat = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.YELLOW) MatId.EMISSIVE else MatId.STANDARD)
        drawPrimitive(unitSphereLow, x + 0.16f, 4.10f, z + 2.6f, 0.14f, 0.14f, 0.14f, yelCol, mat = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.YELLOW) MatId.EMISSIVE else MatId.STANDARD)
        drawPrimitive(unitSphereLow, x - 0.16f, 3.82f, z + 2.6f, 0.14f, 0.14f, 0.14f, grnCol, mat = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.GREEN) MatId.EMISSIVE else MatId.STANDARD)
        drawPrimitive(unitSphereLow, x + 0.16f, 3.82f, z + 2.6f, 0.14f, 0.14f, 0.14f, grnCol, mat = if (sig == com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.GREEN) MatId.EMISSIVE else MatId.STANDARD)
    }

    private fun drawCoralReefSpot3D(x: Float, z: Float, time: Float, waveAmpMul: Float, idx: Int) {
        textures.bind(TexSlot.WHITE)
        // Underwater colorful coral clusters visible below sea surface
        drawPrimitive(unitSphereLow, x - 1.2f, -0.45f, z - 0.8f, 1.3f, 0.85f, 1.1f, Color(0xFFFF7043), mat = MatId.EMISSIVE)
        drawPrimitive(unitSphereLow, x + 1.1f, -0.42f, z + 0.7f, 1.1f, 0.95f, 1.0f, Color(0xFFEC407A), mat = MatId.EMISSIVE)
        drawPrimitive(unitCone, x + 0.2f, -0.25f, z - 0.4f, 0.9f, 1.1f, 0.9f, Color(0xFF26A69A), mat = MatId.EMISSIVE)
        // Bobbing Orange/White Dive Buoy & Spinning Aqua Beacon Ring
        val bob = sin(time * 2.2f + idx * 1.3f) * 0.12f * waveAmpMul
        drawPrimitive(unitCylinderLow, x, -0.10f + bob, z, 0.95f, 0.26f, 0.95f, Color(0xFFFF6D00))
        drawPrimitive(unitCylinderLow, x, 0.55f + bob, z, 0.08f, 1.25f, 0.08f, Color(0xFFECEFF1))
        drawPrimitive(unitCube, x + 0.28f, 1.02f + bob, z, 0.52f, 0.34f, 0.05f, Color(0xFFD50000), mat = MatId.EMISSIVE)
        drawPrimitive(unitCube, x + 0.28f, 1.02f + bob, z, 0.54f, 0.10f, 0.07f, Color.White, rotZ = 28f, mat = MatId.EMISSIVE)
        drawPrimitive(unitCube, x, 1.85f + bob, z, 0.56f, 0.56f, 0.56f, Color(0xFF00E5FF), rotY = time * 64f, mat = MatId.EMISSIVE)
    }

    private fun drawWorldRelic3D(relic: com.example.game.model.WorldRelicDef, time: Float, idx: Int) {
        textures.bind(TexSlot.WHITE)
        val bobY = relic.worldY + 0.18f + sin(time * 3.2f + idx * 0.9f) * 0.11f
        val spin = (time * 68f + idx * 31f) % 360f
        val col = relic.kind.color
        // Pedestal ring on ground + rotating 3D collectible crystal/feather relic
        drawPrimitive(unitCylinderLow, relic.worldX, 0.04f, relic.worldZ, 0.95f, 0.05f, 0.95f, col, alpha = 0.75f, mat = MatId.EMISSIVE)
        when (relic.kind) {
            WorldRelicKind.GOLDEN_FEATHER -> {
                drawPrimitive(unitCube, relic.worldX, bobY, relic.worldZ, 0.14f, 0.64f, 0.34f, col, rotY = spin, rotZ = 18f, mat = MatId.EMISSIVE)
                drawPrimitive(unitCube, relic.worldX, bobY - 0.12f, relic.worldZ, 0.06f, 0.42f, 0.06f, Color(0xFFFFF8E1), rotY = spin, mat = MatId.EMISSIVE)
            }
            WorldRelicKind.SEA_PEARL -> {
                drawPrimitive(unitSphereLow, relic.worldX, bobY, relic.worldZ, 0.38f, 0.38f, 0.38f, col, mat = MatId.EMISSIVE)
                drawPrimitive(unitCylinderLow, relic.worldX, bobY, relic.worldZ, 0.56f, 0.06f, 0.56f, Color(0xFFE0F7FA), rotX = 28f, rotY = spin, mat = MatId.EMISSIVE)
            }
            WorldRelicKind.RARE_FOSSIL -> {
                drawPrimitive(unitCylinderLow, relic.worldX, bobY, relic.worldZ, 0.46f, 0.14f, 0.46f, col, rotX = 72f, rotY = spin, mat = MatId.EMISSIVE)
                drawPrimitive(unitSphereLow, relic.worldX, bobY, relic.worldZ, 0.22f, 0.22f, 0.22f, Color(0xFFFFE0B2), mat = MatId.EMISSIVE)
            }
            WorldRelicKind.ZEN_CRYSTAL -> {
                drawPrimitive(unitCone, relic.worldX, bobY + 0.18f, relic.worldZ, 0.34f, 0.38f, 0.34f, col, rotY = spin, mat = MatId.EMISSIVE)
                drawPrimitive(unitCone, relic.worldX, bobY - 0.18f, relic.worldZ, 0.34f, 0.38f, 0.34f, col, rotX = 180f, rotY = -spin, mat = MatId.EMISSIVE)
            }
        }
    }

    private fun drawRaceGate3D(x: Float, y: Float, z: Float, isSky: Boolean, time: Float) {
        textures.bind(TexSlot.WHITE)
        val col = if (isSky) Color(0xFF00E5FF) else Color(0xFFFFCA28)
        val pulse = 1.0f + sin(time * 5.2f) * 0.08f
        val spin = time * 55f
        pushRoot(x, y, z, yawDeg = spin)
        drawLocalMesh(unitCube, -1.8f * pulse, 0f, 0f, 0.22f, 3.4f, 0.22f, col, mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 1.8f * pulse, 0f, 0f, 0.22f, 3.4f, 0.22f, col, mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0f, 1.7f * pulse, 0f, 3.8f, 0.22f, 0.22f, col, mat = MatId.EMISSIVE)
        drawLocalMesh(unitCube, 0f, -1.7f * pulse, 0f, 3.8f, 0.22f, 0.22f, Color(0xFF26D07C), mat = MatId.EMISSIVE)
        pop()
        if (!isSky) {
            drawPrimitive(unitCylinder, x, 0.06f, z, 3.2f * pulse, 0.05f, 3.2f * pulse, col, mat = MatId.EMISSIVE)
        }
    }

    private fun drawSpinningWheel3D(
        wx: Float,
        wy: Float,
        wz: Float,
        diameter: Float,
        width: Float,
        rimDiameter: Float,
        rimColor: Color,
        wheelSpinDeg: Float,
        steerDeg: Float,
        highDetail: Boolean
    ) {
        pushChild(wx, wy, wz, rx = wheelSpinDeg, ry = steerDeg)
        drawLocalMesh(unitTreadedTire, 0f, 0f, 0f, width, diameter, diameter, Color(0xFF14171A), mat = MatId.STANDARD)
        if (highDetail) {
            drawLocalMesh(unitAlloyRim, 0f, 0f, 0f, width + 0.01f, rimDiameter, rimDiameter, rimColor, mat = -1f)
        }
        pop()
    }

    private fun drawVehicle3D(
        type: VehicleType,
        x: Float,
        y: Float,
        z: Float,
        yawDeg: Float,
        time: Float = 0f,
        highDetail: Boolean = true,
        pitchDeg: Float = 0f,
        rollDeg: Float = 0f,
        wheelSpinDeg: Float = 0f,
        steerNormDeg: Float = 0f,
        speedRatio: Float = 0f,
        neonColor: Color? = null
    ) {
        if (type == VehicleType.NONE) return
        textures.bind(TexSlot.WHITE)
        val body = type.bodyColor
        val accent = type.accentColor
        pushRoot(x, y, z, yawDeg = yawDeg, pitchDeg = pitchDeg, rollDeg = rollDeg)
        if (neonColor != null && !type.isAircraft && !type.isWatercraft) {
            drawLocalMesh(unitCube, 0f, 0.10f, 0f, 1.45f, 0.03f, 2.85f, neonColor, alpha = 0.85f, mat = MatId.EMISSIVE)
        }
        when (type.styleTag) {
            "BIKE" -> {
                drawSpinningWheel3D(0f, 0.28f, 0.64f, 0.54f, 0.08f, 0.34f, accent, wheelSpinDeg, steerNormDeg, highDetail)
                drawSpinningWheel3D(0f, 0.28f, -0.62f, 0.54f, 0.08f, 0.34f, accent, wheelSpinDeg, 0f, highDetail)
                drawLocalMesh(unitCube, 0f, 0.44f, 0f, 0.12f, 0.12f, 1.08f, body, rx = -8f)
                drawLocalMesh(unitCube, 0f, 0.52f, -0.05f, 0.16f, 0.26f, 0.24f, Color(0xFF263238))
                drawLocalMesh(unitCube, 0f, 0.78f, -0.34f, 0.24f, 0.08f, 0.30f, Color(0xFF3E2723))
                drawLocalMesh(unitCylinderLow, 0f, 0.66f, 0.50f, 0.06f, 0.72f, 0.06f, Color(0xFF90A4AE), rx = -16f, ry = steerNormDeg * 0.7f)
                drawLocalMesh(unitCube, 0f, 1.00f, 0.40f, 0.62f, 0.05f, 0.07f, Color(0xFF37474F), ry = steerNormDeg * 0.7f)
                drawLocalMesh(unitCube, 0f, 0.80f, 0.64f, 0.34f, 0.22f, 0.26f, accent, mat = MatId.WOOD)
                drawLocalMesh(unitSphereLow, 0f, 0.94f, 0.54f, 0.12f, 0.12f, 0.08f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
            }
            "SCOOTER" -> {
                drawSpinningWheel3D(0f, 0.24f, 0.68f, 0.46f, 0.14f, 0.28f, accent, wheelSpinDeg, steerNormDeg, highDetail)
                drawSpinningWheel3D(0f, 0.24f, -0.66f, 0.46f, 0.14f, 0.28f, accent, wheelSpinDeg, 0f, highDetail)
                drawLocalMesh(unitCube, 0f, 0.32f, 0f, 0.44f, 0.12f, 0.92f, Color(0xFF283238))
                drawLocalMesh(unitCube, 0f, 0.56f, -0.36f, 0.46f, 0.34f, 0.68f, body)
                drawLocalMesh(unitCube, 0f, 0.78f, -0.25f, 0.36f, 0.12f, 0.54f, Color(0xFF2B2118))
                drawLocalMesh(unitCube, 0f, 0.68f, 0.52f, 0.38f, 0.62f, 0.24f, body, rx = -14f, ry = steerNormDeg * 0.65f)
                drawLocalMesh(unitCube, 0f, 1.04f, 0.42f, 0.68f, 0.07f, 0.09f, Color(0xFFCFD8DC), ry = steerNormDeg * 0.65f)
                drawLocalMesh(unitSphereLow, 0f, 0.92f, 0.66f, 0.16f, 0.16f, 0.10f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                drawLocalMesh(unitCube, 0f, 0.96f, -0.78f, 0.46f, 0.38f, 0.44f, accent)
            }
            "MOTO" -> {
                drawSpinningWheel3D(0f, 0.31f, 0.84f, 0.60f, 0.15f, 0.36f, accent, wheelSpinDeg, steerNormDeg, highDetail)
                drawSpinningWheel3D(0f, 0.31f, -0.82f, 0.60f, 0.18f, 0.36f, accent, wheelSpinDeg, 0f, highDetail)
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitMotoFrame, 0f, 0.66f, 0.04f, 0.72f, 0.62f, 1.54f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCylinderLow, -0.11f, 0.68f, 0.64f, 0.06f, 0.74f, 0.06f, Color(0xFFCFD8DC), rx = -24f, ry = steerNormDeg * 0.6f, mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCylinderLow, 0.11f, 0.68f, 0.64f, 0.06f, 0.74f, 0.06f, Color(0xFFCFD8DC), rx = -24f, ry = steerNormDeg * 0.6f, mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCube, 0f, 1.02f, 0.46f, 0.76f, 0.06f, 0.08f, Color(0xFF263238), ry = steerNormDeg * 0.6f)
                drawLocalMesh(unitSphereLow, 0f, 0.94f, 0.74f, 0.18f, 0.18f, 0.14f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                drawLocalMesh(unitCube, 0f, 0.94f, -0.82f, 0.48f, 0.34f, 0.42f, accent, mat = MatId.CLEARCOAT)
            }
            "ATV" -> {
                for (i in 0 until 4) {
                    val wx = VAN_WHEEL_X[i] * 0.68f
                    val wz = VAN_WHEEL_Z[i] * 0.66f
                    drawSpinningWheel3D(wx, 0.28f, wz, 0.54f, 0.26f, 0.26f, accent, wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitCube, 0f, 0.52f, 0f, 0.96f, 0.28f, 1.48f, body, mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCube, 0f, 0.74f, -0.18f, 0.44f, 0.20f, 0.72f, Color(0xFF1E2228))
                drawLocalMesh(unitCube, 0f, 0.72f, 0.52f, 0.88f, 0.16f, 0.44f, accent, mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCube, 0f, 0.96f, 0.34f, 0.78f, 0.07f, 0.09f, Color(0xFF263238))
                drawLocalMesh(unitCube, -0.26f, 0.68f, 0.75f, 0.18f, 0.11f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                drawLocalMesh(unitCube, 0.26f, 0.68f, 0.75f, 0.18f, 0.11f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                drawLocalMesh(unitCube, 0f, 0.88f, -0.68f, 0.68f, 0.32f, 0.42f, Color(0xFF37474F))
            }
            "SEDAN" -> {
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitCarChassis, 0f, 0.50f, 0.05f, 1.76f, 0.62f, 3.65f, body, mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 0.96f, -0.06f, 1.46f, 0.56f, 1.82f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                for (i in 0 until 4) {
                    val wx = VAN_WHEEL_X[i] * 0.96f
                    val wz = VAN_WHEEL_Z[i] * 0.94f
                    drawSpinningWheel3D(wx, 0.26f, wz, 0.52f, 0.20f, 0.32f, Color(0xFFCFD8DC), wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.84f, 0.84f, 0.54f, 0.16f, 0.09f, 0.12f, body, mat = MatId.CLEARCOAT)
                    drawLocalMesh(unitCube, 0.84f, 0.84f, 0.54f, 0.16f, 0.09f, 0.12f, body, mat = MatId.CLEARCOAT)
                    drawLocalMesh(unitCube, -0.58f, 0.48f, 1.88f, 0.28f, 0.12f, 0.06f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.58f, 0.48f, 1.88f, 0.28f, 0.12f, 0.06f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, -0.60f, 0.54f, -1.78f, 0.28f, 0.11f, 0.05f, Color(0xFFFF2A2A), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.60f, 0.54f, -1.78f, 0.28f, 0.11f, 0.05f, Color(0xFFFF2A2A), mat = MatId.EMISSIVE)
                }
            }
            "SUV" -> {
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitSuvChassis, 0f, 0.62f, 0.05f, 1.94f, 0.72f, 3.98f, body, mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 1.18f, -0.16f, 1.72f, 0.68f, 2.52f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCube, 0f, 1.54f, -0.22f, 1.46f, 0.06f, 2.08f, accent, mat = MatId.CLEARCOAT)
                for (i in 0 until 4) {
                    val wx = VAN_WHEEL_X[i] * 1.06f
                    val wz = VAN_WHEEL_Z[i] * 1.08f
                    drawSpinningWheel3D(wx, 0.34f, wz, 0.68f, 0.24f, 0.42f, accent, wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.68f, 0.62f, 2.04f, 0.32f, 0.15f, 0.06f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.68f, 0.62f, 2.04f, 0.32f, 0.15f, 0.06f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, -0.70f, 0.68f, -1.94f, 0.30f, 0.14f, 0.06f, Color(0xFFFF2A2A), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.70f, 0.68f, -1.94f, 0.30f, 0.14f, 0.06f, Color(0xFFFF2A2A), mat = MatId.EMISSIVE)
                }
            }
            "SPORT", "SUPERCAR" -> {
                val isSuper = type.styleTag == "SUPERCAR"
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitSportChassis, 0f, 0.42f, 0.05f, 1.92f, 0.52f, 3.92f, body, mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 0.82f, -0.10f, 1.52f, 0.48f, 1.72f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCube, 0f, 0.64f, 0.14f, if (isSuper) 0.34f else 0.22f, 0.025f, 3.65f, accent, mat = MatId.CLEARCOAT)
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.60f, 0.74f, -1.68f, 0.08f, 0.26f, 0.12f, Color(0xFF181B20))
                    drawLocalMesh(unitCube, 0.60f, 0.74f, -1.68f, 0.08f, 0.26f, 0.12f, Color(0xFF181B20))
                    drawLocalMesh(unitCube, -0.92f, 0.68f, 0.52f, 0.18f, 0.08f, 0.12f, accent, mat = MatId.CLEARCOAT)
                    drawLocalMesh(unitCube, 0.92f, 0.68f, 0.52f, 0.18f, 0.08f, 0.12f, accent, mat = MatId.CLEARCOAT)
                }
                drawLocalMesh(unitAeroWing, 0f, 0.88f, -1.72f, if (isSuper) 1.82f else 1.56f, 0.12f, 0.34f, accent, mat = MatId.CLEARCOAT)
                for (i in 0 until 4) {
                    val wx = VAN_WHEEL_X[i]
                    val wz = VAN_WHEEL_Z[i] * 1.05f
                    drawSpinningWheel3D(wx, 0.26f, wz, 0.52f, 0.22f, 0.34f, accent, wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.64f, 0.45f, 2.01f, 0.34f, 0.11f, 0.06f, Color(0xFFE0F7FA), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.64f, 0.45f, 2.01f, 0.34f, 0.11f, 0.06f, Color(0xFFE0F7FA), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, -0.64f, 0.48f, -1.90f, 0.34f, 0.10f, 0.05f, Color(0xFFFF1744), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.64f, 0.48f, -1.90f, 0.34f, 0.10f, 0.05f, Color(0xFFFF1744), mat = MatId.EMISSIVE)
                }
            }
            "PICKUP" -> {
                val lift = if (type == VehicleType.MONSTER_TRUCK) 0.45f else 0f
                val wheelScale = if (type == VehicleType.MONSTER_TRUCK) 1.55f else 1.0f
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitPickupBody, 0f, 0.58f + lift, 0.10f, 1.84f, 0.62f, 3.88f, body, mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 1.12f + lift, 0.46f, 1.56f, 0.56f, 1.44f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.35f, 1.04f + lift, -0.85f, 0.50f, 0.40f, 0.50f, Color(0xFFD1A06A), mat = MatId.WOOD)
                    drawLocalMesh(unitCube, 0.34f, 1.00f + lift, -1.10f, 0.46f, 0.32f, 0.46f, accent)
                }
                for (i in 0 until 4) {
                    val wx = VAN_WHEEL_X[i] * 1.06f
                    val wz = VAN_WHEEL_Z[i] * 1.08f
                    val r = 0.32f * wheelScale
                    drawSpinningWheel3D(wx, r, wz, 0.64f * wheelScale, 0.24f * wheelScale, 0.38f * wheelScale, accent, wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.64f, 0.54f + lift, 2.04f, 0.30f, 0.16f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.64f, 0.54f + lift, 2.04f, 0.30f, 0.16f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                }
            }
            "VAN" -> {
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitVanBody, 0f, 0.60f, 0.05f, 1.78f, 0.72f, 3.70f, body, mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 1.14f, -0.25f, 1.62f, 0.64f, 2.75f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCube, 0f, 0.72f, -0.45f, 1.79f, 0.16f, 2.45f, accent, mat = MatId.CLEARCOAT)
                for (i in 0 until 4) {
                    val wx = VAN_WHEEL_X[i]
                    val wz = VAN_WHEEL_Z[i]
                    drawSpinningWheel3D(wx, 0.28f, wz, 0.56f, 0.20f, 0.34f, Color(0xFFB8C4D0), wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.60f, 0.52f, 1.90f, 0.30f, 0.15f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.60f, 0.52f, 1.90f, 0.30f, 0.15f, 0.05f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                }
            }
            "TRUCK" -> {
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitTruckCab, 0f, 1.02f, 1.32f, 2.05f, 1.48f, 1.85f, body, mat = -1f)
                drawLocalMesh(unitCube, 0f, 1.42f, -1.05f, 2.12f, 1.72f, 3.25f, accent, mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCube, 0f, 1.42f, -1.05f, 2.16f, 0.32f, 2.95f, body, mat = MatId.CLEARCOAT)
                textures.bind(TexSlot.WHITE)
                for (i in 0 until 4) {
                    val wx = VAN_WHEEL_X[i] * 1.12f
                    val wz = VAN_WHEEL_Z[i] * 1.25f
                    drawSpinningWheel3D(wx, 0.34f, wz, 0.68f, 0.26f, 0.38f, Color(0xFFCFD8DC), wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.72f, 0.62f, 2.24f, 0.34f, 0.18f, 0.06f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.72f, 0.62f, 2.24f, 0.34f, 0.18f, 0.06f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                }
            }
            "DRONE" -> {
                val spin = time * (980f + speedRatio * 900f)
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitCube, 0f, 0.55f, 0f, 0.95f, 0.34f, 1.25f, body, mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCube, 0f, 0.32f, 0f, 0.72f, 0.26f, 0.78f, accent, mat = MatId.CLEARCOAT)
                textures.bind(TexSlot.WHITE)
                for (i in 0 until 4) {
                    val ax = VAN_WHEEL_X[i] * 1.15f
                    val az = VAN_WHEEL_Z[i] * 0.85f
                    drawLocalMesh(unitCube, ax * 0.55f, 0.65f, az * 0.55f, 0.14f, 0.10f, 0.95f, Color(0xFF263238))
                    drawLocalMesh(unitCylinderLow, ax, 0.78f, az, 0.20f, 0.14f, 0.20f, body)
                    drawLocalMesh(unitCube, ax, 0.88f, az, 0.92f, 0.03f, 0.12f, accent, ry = spin + i * 45f, mat = MatId.EMISSIVE)
                }
            }
            "HELI" -> {
                val spin = time * (760f + speedRatio * 960f)
                textures.bind(TexSlot.WHITE)
                // Skid Landing Gear & Struts
                drawLocalMesh(unitCylinderLow, -0.74f, 0.12f, 0.15f, 0.08f, 2.5f, 0.08f, Color(0xFF455A64), rx = 90f)
                drawLocalMesh(unitCylinderLow, 0.74f, 0.12f, 0.15f, 0.08f, 2.5f, 0.08f, Color(0xFF455A64), rx = 90f)
                drawLocalMesh(unitCylinderLow, -0.56f, 0.36f, 0.65f, 0.06f, 0.55f, 0.06f, Color(0xFF455A64), rz = -28f)
                drawLocalMesh(unitCylinderLow, 0.56f, 0.36f, 0.65f, 0.06f, 0.55f, 0.06f, Color(0xFF455A64), rz = 28f)
                drawLocalMesh(unitCylinderLow, -0.56f, 0.36f, -0.45f, 0.06f, 0.55f, 0.06f, Color(0xFF455A64), rz = -28f)
                drawLocalMesh(unitCylinderLow, 0.56f, 0.36f, -0.45f, 0.06f, 0.55f, 0.06f, Color(0xFF455A64), rz = 28f)
                // Sculpted Helicopter Fuselage + Integrated Glazed Canopy & Tail Boom
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitHeliFuselage, 0f, 1.02f, -0.45f, 2.25f, 1.68f, 5.20f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                // Main Rotor Mast & Spinning Blades
                drawLocalMesh(unitCylinderLow, 0f, 1.82f, 0.15f, 0.18f, 0.44f, 0.18f, Color(0xFF263238))
                drawLocalMesh(unitCube, 0f, 2.02f, 0.15f, 4.9f, 0.04f, 0.22f, Color(0xFF1A1E24), ry = spin)
                drawLocalMesh(unitCube, 0f, 2.02f, 0.15f, 0.22f, 0.04f, 4.9f, accent, ry = spin)
                // Tail Rotor
                drawLocalMesh(unitCube, 0.16f, 1.56f, -2.92f, 0.05f, 0.85f, 0.12f, accent, rx = spin)
            }
            "PROP_PLANE" -> {
                val spin = time * (1120f + speedRatio * 1240f)
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitPropPlaneAirframe, 0f, 0.88f, 0f, 4.85f, 1.75f, 4.25f, body, mat = -1f)
                drawLocalMesh(unitJetCanopy, 0f, 1.18f, 0.35f, 0.56f, 0.44f, 1.12f, Color(0xFF38BDF8), mat = -1f)
                textures.bind(TexSlot.WHITE)
                if (highDetail) {
                    drawLocalMesh(unitSphereLow, -2.35f, 0.96f, 0.18f, 0.12f, 0.12f, 0.12f, Color(0xFFFF3D00), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitSphereLow, 2.35f, 0.96f, 0.18f, 0.12f, 0.12f, 0.12f, Color(0xFF00E676), mat = MatId.EMISSIVE)
                }
                drawLocalMesh(unitTwistedProp, 0f, 0.88f, 2.16f, 1.42f, 1.42f, 0.36f, accent, rz = spin, mat = -1f)
            }
            "JET", "ROCKET" -> {
                val isRocket = type.styleTag == "ROCKET"
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitSupersonicJet, 0f, 0.98f, 0f, 4.40f, 1.65f, 5.40f, body, mat = -1f)
                drawLocalMesh(unitJetCanopy, 0f, 1.24f, 0.92f, 0.62f, 0.48f, 1.42f, Color(0xFF4DD0E1), mat = -1f)
                textures.bind(TexSlot.WHITE)
                // Twin Afterburner / Plasma Thruster Glow scaled with throttle speedRatio
                val flameCol = if (isRocket) Color(0xFF00E5FF) else Color(0xFFFF9100)
                val flameLen = 0.85f + speedRatio * 1.15f + sin(time * 24f) * 0.08f
                val flameW = 0.34f + speedRatio * 0.14f
                drawLocalMesh(unitCone, -0.45f, 0.96f, -2.75f - flameLen * 0.35f, flameW, flameLen, flameW, flameCol, rx = -90f, mat = MatId.EMISSIVE)
                drawLocalMesh(unitCone, 0.45f, 0.96f, -2.75f - flameLen * 0.35f, flameW, flameLen, flameW, flameCol, rx = -90f, mat = MatId.EMISSIVE)
            }
            "BOAT" -> {
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitBoatHull, 0f, 0.28f, 0.15f, 2.05f, 0.72f, 4.95f, body, mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 0.86f, 0.45f, 1.38f, 0.54f, 1.36f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.45f, 0.96f, 1.10f, 0.32f, 0.14f, 0.06f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.45f, 0.96f, 1.10f, 0.32f, 0.14f, 0.06f, Color(0xFFFFF3B0), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0f, 0.35f, -2.35f, 0.48f, 0.56f, 0.40f, Color(0xFF263238))
                    if (speedRatio > 0.15f) {
                        drawLocalMesh(unitWedge, 0f, 0.02f, -2.85f, 1.55f + speedRatio * 0.8f, 0.05f, 1.8f, Color(0xFFE0F7FA), mat = MatId.WATER)
                    }
                }
            }
            "SAILBOAT" -> {
                textures.bind(TexSlot.WOOD)
                drawLocalMesh(unitBoatHull, 0f, 0.30f, 0.2f, 2.15f, 0.78f, 5.5f, body, mat = -1f)
                drawLocalMesh(unitCylinder, 0f, 2.45f, 0.1f, 0.11f, 4.3f, 0.11f, Color(0xFF8C6D53), mat = MatId.WOOD)
                textures.bind(TexSlot.FABRIC)
                drawLocalMesh(unitCurvedSail, 0.12f, 2.65f, -0.82f, 0.55f, 3.1f, 1.95f, Color(0xFFFDFBF7), ry = -8f)
                drawLocalMesh(unitCurvedSail, -0.10f, 2.25f, 1.12f, 0.45f, 2.35f, 1.48f, accent, ry = 8f)
                textures.bind(TexSlot.WHITE)
            }
            "YACHT" -> {
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitBoatHull, 0f, 0.42f, 0.2f, 2.75f, 1.04f, 7.2f, body, mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 1.02f, 0.1f, 2.18f, 0.82f, 3.8f, Color(0xFFF4F8FB), mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 1.60f, -0.35f, 1.76f, 0.48f, 2.35f, Color(0xFFECEFF1), mat = -1f)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCube, 0f, 1.84f, -0.35f, 1.82f, 0.08f, 2.4f, accent, mat = MatId.CLEARCOAT)
                if (highDetail) {
                    drawLocalMesh(unitCylinderLow, 0f, 2.25f, -0.8f, 0.16f, 0.72f, 0.16f, Color(0xFFCFD8DC))
                    drawLocalMesh(unitSphereLow, 0f, 2.66f, -0.8f, 0.24f, 0.24f, 0.24f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
                }
            }
            "CARGO_SHIP" -> {
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitBoatHull, 0f, 0.56f, 0.2f, 3.15f, 1.35f, 8.6f, body, mat = -1f)
                drawLocalMesh(unitCube, 0f, 0.08f, -0.1f, 2.85f, 0.28f, 7.2f, Color(0xFFC62828), mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCube, 0f, 1.55f, -2.5f, 2.3f, 1.45f, 1.5f, Color(0xFFF5F7FA), mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCube, 0f, 2.02f, -1.72f, 2.0f, 0.42f, 0.14f, Color(0xFF284664), mat = MatId.GLASS)
                drawLocalMesh(unitCube, -0.62f, 1.28f, 0.6f, 1.05f, 0.82f, 1.95f, accent)
                drawLocalMesh(unitCube, 0.62f, 1.28f, 0.6f, 1.05f, 0.82f, 1.95f, Color(0xFFD84315))
                drawLocalMesh(unitCube, 0f, 1.28f, 2.7f, 2.1f, 0.82f, 1.75f, Color(0xFF2E7D32))
            }
            "LIMO" -> {
                textures.bind(TexSlot.METAL_PANEL)
                drawLocalMesh(unitCarChassis, 0f, 0.50f, 0f, 1.96f, 0.68f, 5.55f, body, mat = -1f)
                drawLocalMesh(unitCarCabin, 0f, 0.98f, -0.25f, 1.76f, 0.58f, 3.45f, body, mat = -1f)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCube, 0f, 0.68f, 0f, 1.98f, 0.08f, 5.2f, accent, mat = MatId.CLEARCOAT)
                drawLocalMesh(unitCylinderLow, -0.78f, 0.96f, 2.3f, 0.04f, 0.56f, 0.04f, accent)
                drawLocalMesh(unitCube, -0.78f, 1.14f, 2.16f, 0.04f, 0.20f, 0.32f, Color(0xFF1565C0), mat = MatId.EMISSIVE)
                drawLocalMesh(unitCylinderLow, 0.78f, 0.96f, 2.3f, 0.04f, 0.56f, 0.04f, accent)
                drawLocalMesh(unitCube, 0.78f, 1.14f, 2.16f, 0.04f, 0.20f, 0.32f, Color(0xFFD32F2F), mat = MatId.EMISSIVE)
                for (i in 0 until 4) {
                    val wx = if (i % 2 == 0) -0.92f else 0.92f
                    val wz = if (i < 2) 1.72f else -1.72f
                    drawSpinningWheel3D(wx, 0.28f, wz, 0.58f, 0.22f, 0.32f, accent, wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
                if (highDetail) {
                    drawLocalMesh(unitCube, -0.66f, 0.46f, 2.74f, 0.34f, 0.16f, 0.05f, Color(0xFFFFFFFF), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCube, 0.66f, 0.46f, 2.74f, 0.34f, 0.16f, 0.05f, Color(0xFFFFFFFF), mat = MatId.EMISSIVE)
                }
            }
            "UFO" -> {
                // Galactic Saucer UFO with Glowing Plasma Ring
                val spin = time * 140f
                drawLocalMesh(unitSphere, 0f, 0.85f, 0f, 4.4f, 0.68f, 4.4f, body)
                drawLocalMesh(unitSphere, 0f, 1.24f, 0f, 2.0f, 1.05f, 2.0f, accent, mat = MatId.EMISSIVE)
                drawLocalMesh(unitCylinderLow, 0f, 0.56f, 0f, 3.8f, 0.14f, 3.8f, accent, ry = spin, mat = MatId.EMISSIVE)
                for (u in 0 until 4) {
                    val ang = (u * 90f + spin) * (Math.PI / 180.0)
                    val ux = (cos(ang) * 1.75).toFloat()
                    val uz = (sin(ang) * 1.75).toFloat()
                    drawLocalMesh(unitSphereLow, ux, 0.85f, uz, 0.34f, 0.24f, 0.34f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
                }
            }
            "ROVER" -> {
                // 6-Wheel Lunar Space Exploration Rover
                drawLocalMesh(unitCube, 0f, 0.58f, 0f, 1.72f, 0.42f, 2.85f, body)
                drawLocalMesh(unitCube, 0f, 1.02f, 0.45f, 1.28f, 0.46f, 1.15f, accent, mat = MatId.EMISSIVE)
                drawLocalMesh(unitCube, 0f, 0.92f, -0.85f, 1.65f, 0.08f, 1.05f, Color(0xFF0D47A1))
                for (i in 0 until 4) {
                    val wx = VAN_WHEEL_X[i] * 1.08f
                    val wz = VAN_WHEEL_Z[i] * 0.95f
                    drawSpinningWheel3D(wx, 0.34f, wz, 0.68f, 0.28f, 0.38f, accent, wheelSpinDeg, if (i < 2) steerNormDeg else 0f, highDetail)
                }
            }
            "JETSKI" -> {
                // Sleek Aqua Water-Jet Craft
                drawLocalMesh(unitCube, 0f, 0.26f, 0f, 1.15f, 0.42f, 2.55f, body)
                drawLocalMesh(unitWedge, 0f, 0.28f, 1.48f, 0.96f, 0.38f, 0.72f, accent, rx = 90f)
                drawLocalMesh(unitCube, 0f, 0.62f, -0.15f, 0.52f, 0.28f, 1.25f, Color(0xFF1E2228))
                drawLocalMesh(unitCube, 0f, 0.78f, 0.58f, 0.72f, 0.08f, 0.14f, accent)
            }
            "SUBMARINE" -> {
                // Deep-Sea Yellow/Teal Research Bathyscaphe
                drawLocalMesh(unitSphere, 0f, 0.62f, 0f, 1.85f, 1.45f, 4.65f, body)
                drawLocalMesh(unitCylinderLow, 0f, 1.38f, 0.15f, 0.78f, 0.72f, 0.78f, accent)
                drawLocalMesh(unitSphereLow, 0f, 0.65f, 1.95f, 0.95f, 0.85f, 0.95f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
                drawLocalMesh(unitCube, 0f, 0.62f, -2.42f, 1.15f, 0.12f, 0.14f, accent, rz = time * 420f)
            }
            else -> Unit
        }
        pop()
    }

    // =====================================================================
    // ARTICULATED 3D HUMAN CHARACTER (Tailored Non-Round Anatomy & Crisp Face)
    // =====================================================================
    private fun drawArticulatedPerson3D(
        x: Float,
        z: Float,
        facingYawDeg: Float,
        walkSpeed: Float,
        shirtColor: Color,
        pantsColor: Color,
        hairColor: Color,
        isThief: Boolean,
        hasCarryBag: Boolean,
        hasApron: Boolean,
        time: Float,
        phaseOffset: Float = 0f,
        headLookOffsetDeg: Float = 0f,
        hairStyle: Int = 0,
        hasGlasses: Boolean = false,
        hasCap: Boolean = false,
        hasStolenPetCage: Boolean = false,
        isPolice: Boolean = false,
        highDetail: Boolean = true,
        baseY: Float = 0f
    ) {
        textures.bind(TexSlot.FABRIC)
        val isMoving = walkSpeed > 0.05f
        val phase = time * 6.8f * walkSpeed + phaseOffset
        val stride = if (isMoving) sin(phase) else 0f
        val bounce = if (isMoving) abs(cos(phase)) * 0.040f else sin(time * 2.1f + phaseOffset) * 0.007f
        val torsoTwist = if (isMoving) stride * 6f else 0f
        val leanForward = if (isThief) 14f else if (isMoving) 5f else 0f
        val skinCol = if (isThief) Color(0xFFDAB18D) else Color(0xFFF3C8A0)
        val noseCol = if (isThief) Color(0xFFCCA07A) else Color(0xFFE5B48B)
        val shoeCol = if (isThief) Color(0xFF141619) else Color(0xFF2B2E34)
        val cuffColor = Color(0xFFF4F1EA)

        // Root in +Z forward local coordinates
        pushRoot(x, baseY + bounce, z, yawDeg = facingYawDeg)

        // Pelvis / Tailored Hips + Flat Leather Belt with Brass Buckle at y = 0.88
        pushChild(0f, 0.88f, 0f, ry = -torsoTwist * 0.5f)
        drawLocalMesh(unitTorso, 0f, 0.01f, 0f, 0.35f, 0.16f, 0.21f, pantsColor)
        textures.bind(TexSlot.WHITE)
        drawLocalMesh(unitLimb, 0f, 0.072f, 0f, 0.33f, 0.044f, 0.20f, Color(0xFF2B2118))
        if (highDetail) {
            drawLocalMesh(unitCube, 0f, 0.072f, 0.105f, 0.056f, 0.044f, 0.014f, Color(0xFFD4AF37))
        }
        textures.bind(TexSlot.FABRIC)

        // LEFT LEG (Tailored Trousers via unitLimb — zero sausage-capsule bulge)
        val leftHipPitch = stride * 28f
        val leftKneePitch = if (isMoving) (-cos(phase).coerceAtLeast(0f)) * 42f - 4f else 0f
        pushChild(-0.100f, -0.02f, 0f, rx = leftHipPitch)
        drawLocalMesh(unitLimb, 0f, -0.205f, 0f, 0.148f, 0.43f, 0.148f, pantsColor)
        pushChild(0f, -0.42f, 0f, rx = leftKneePitch)
        drawLocalMesh(unitLimb, 0f, 0.0f, 0f, 0.128f, 0.07f, 0.128f, pantsColor)
        drawLocalMesh(unitLimb, 0f, -0.195f, 0f, 0.122f, 0.41f, 0.126f, pantsColor)
        textures.bind(TexSlot.WHITE)
        drawLocalMesh(unitShoe, 0f, -0.405f, 0.035f, 0.128f, 0.092f, 0.23f, shoeCol)
        drawLocalMesh(unitShoe, 0f, -0.440f, 0.035f, 0.134f, 0.030f, 0.24f, Color.White)
        textures.bind(TexSlot.FABRIC)
        pop()
        pop()

        // RIGHT LEG
        val rightHipPitch = -stride * 28f
        val rightKneePitch = if (isMoving) (cos(phase).coerceAtLeast(0f)) * 42f - 4f else 0f
        pushChild(0.100f, -0.02f, 0f, rx = rightHipPitch)
        drawLocalMesh(unitLimb, 0f, -0.205f, 0f, 0.148f, 0.43f, 0.148f, pantsColor)
        pushChild(0f, -0.42f, 0f, rx = rightKneePitch)
        drawLocalMesh(unitLimb, 0f, 0.0f, 0f, 0.128f, 0.07f, 0.128f, pantsColor)
        drawLocalMesh(unitLimb, 0f, -0.195f, 0f, 0.122f, 0.41f, 0.126f, pantsColor)
        textures.bind(TexSlot.WHITE)
        drawLocalMesh(unitShoe, 0f, -0.405f, 0.035f, 0.128f, 0.092f, 0.23f, shoeCol)
        drawLocalMesh(unitShoe, 0f, -0.440f, 0.035f, 0.134f, 0.030f, 0.24f, Color.White)
        textures.bind(TexSlot.FABRIC)
        pop()
        pop()

        // UPPER TORSO (Structured Shoulders, Crisp Collar & Angular Jacket Lapels)
        pushChild(0f, 0.08f, 0f, rx = leanForward, ry = torsoTwist)
        drawLocalMesh(unitTorso, 0f, 0.26f, 0f, 0.43f, 0.54f, 0.24f, shirtColor)
        textures.bind(TexSlot.WHITE)
        drawLocalMesh(unitTorso, 0f, 0.46f, 0.068f, 0.14f, 0.13f, 0.11f, cuffColor)
        // Tailored flat-faceted jacket lapels & center placket (crisp wedges, no round noodles)
        drawLocalMesh(unitWedge, -0.052f, 0.40f, 0.114f, 0.044f, 0.17f, 0.016f, shirtColor, rz = -16f)
        drawLocalMesh(unitWedge, 0.052f, 0.40f, 0.114f, 0.044f, 0.17f, 0.016f, shirtColor, rz = 16f)
        drawLocalMesh(unitCube, 0f, 0.21f, 0.118f, 0.012f, 0.24f, 0.010f, Color(0xFF1F242A))
        textures.bind(TexSlot.FABRIC)
        if (hasApron) {
            drawLocalMesh(unitTorso, 0f, 0.18f, 0.042f, 0.34f, 0.38f, 0.22f, Color(0xFF1B8A8F))
            textures.bind(TexSlot.WHITE)
            drawLocalMesh(unitCube, 0.075f, 0.32f, 0.138f, 0.075f, 0.042f, 0.014f, Color(0xFFFFD54F))
            textures.bind(TexSlot.FABRIC)
        }
        if (isPolice) {
            textures.bind(TexSlot.WHITE)
            // Gold police chest badge & dark tactical shoulder epaulets
            drawLocalMesh(unitCube, -0.095f, 0.36f, 0.126f, 0.052f, 0.058f, 0.014f, Color(0xFFFFD54F))
            drawLocalMesh(unitCube, -0.19f, 0.505f, 0f, 0.095f, 0.022f, 0.075f, Color(0xFF0A1629))
            drawLocalMesh(unitCube, 0.19f, 0.505f, 0f, 0.095f, 0.022f, 0.075f, Color(0xFF0A1629))
            textures.bind(TexSlot.FABRIC)
        }

        // LEFT ARM + Tailored Shoulder Cap + Watch + Sculpted Hand
        val lShoulderPitch = -stride * 26f
        val lElbowPitch = if (isMoving) 18f + (stride.coerceAtLeast(0f)) * 22f else 12f
        pushChild(-0.240f, 0.46f, 0f, rx = lShoulderPitch, rz = -6f)
        drawLocalMesh(unitLimb, 0f, -0.015f, 0f, 0.118f, 0.085f, 0.118f, shirtColor)
        drawLocalMesh(unitLimb, 0f, -0.14f, 0f, 0.112f, 0.28f, 0.112f, shirtColor)
        drawLocalMesh(unitLimb, 0f, -0.265f, 0f, 0.106f, 0.032f, 0.106f, cuffColor)
        pushChild(0f, -0.28f, 0f, rx = lElbowPitch)
        if (isThief) {
            textures.bind(TexSlot.FABRIC)
            drawLocalMesh(unitLimb, 0f, -0.13f, 0f, 0.092f, 0.26f, 0.092f, shirtColor)
            textures.bind(TexSlot.SKIN)
        } else {
            textures.bind(TexSlot.SKIN)
            drawLocalMesh(unitLimb, 0f, -0.13f, 0f, 0.092f, 0.26f, 0.092f, skinCol, mat = MatId.SKIN_ORGANIC)
            if (highDetail) {
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitLimb, 0f, -0.222f, 0f, 0.090f, 0.024f, 0.090f, Color(0xFF2B2E34))
                textures.bind(TexSlot.SKIN)
            }
        }
        drawLocalMesh(unitHand, 0f, -0.292f, 0.004f, 0.078f, 0.140f, 0.058f, skinCol, mat = -1f)
        pop()
        pop()

        // RIGHT ARM + Sculpted 5-Digit Hand + Optional Tote Bag / Thief Sack
        textures.bind(TexSlot.FABRIC)
        val rShoulderPitch = if (hasCarryBag) 10f - stride * 14f else stride * 26f
        val rElbowPitch = if (hasCarryBag) 24f else if (isMoving) 18f + ((-stride).coerceAtLeast(0f)) * 22f else 12f
        pushChild(0.240f, 0.46f, 0f, rx = rShoulderPitch, rz = 6f)
        drawLocalMesh(unitLimb, 0f, -0.015f, 0f, 0.118f, 0.085f, 0.118f, shirtColor)
        drawLocalMesh(unitLimb, 0f, -0.14f, 0f, 0.112f, 0.28f, 0.112f, shirtColor)
        drawLocalMesh(unitLimb, 0f, -0.265f, 0f, 0.106f, 0.032f, 0.106f, cuffColor)
        pushChild(0f, -0.28f, 0f, rx = rElbowPitch)
        if (isThief) {
            textures.bind(TexSlot.FABRIC)
            drawLocalMesh(unitLimb, 0f, -0.13f, 0f, 0.092f, 0.26f, 0.092f, shirtColor)
            textures.bind(TexSlot.SKIN)
        } else {
            textures.bind(TexSlot.SKIN)
            drawLocalMesh(unitLimb, 0f, -0.13f, 0f, 0.092f, 0.26f, 0.092f, skinCol, mat = MatId.SKIN_ORGANIC)
        }
        drawLocalMesh(unitHand, 0f, -0.292f, 0.004f, 0.078f, 0.140f, 0.058f, skinCol, ry = 180f, mat = -1f)
        if (isThief && hasStolenPetCage) {
            textures.bind(TexSlot.WOOD)
            drawLocalMesh(unitCube, 0.06f, -0.42f, 0.03f, 0.24f, 0.26f, 0.22f, Color(0xFF8C654C), mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawLocalMesh(unitCube, 0.06f, -0.41f, 0.03f, 0.20f, 0.16f, 0.24f, Color(0xFFD4AF37))
            drawLocalMesh(unitSphereLow, 0.06f, -0.41f, 0.03f, 0.11f, 0.11f, 0.11f, Color(0xFF4DD0E1), mat = MatId.EMISSIVE)
        } else if (isThief) {
            textures.bind(TexSlot.FABRIC)
            drawLocalMesh(unitTorso, 0.06f, -0.41f, 0.03f, 0.26f, 0.34f, 0.24f, Color(0xFF9C7A4C), rz = 180f)
        } else if (isPolice && hasCarryBag) {
            // Police citation clipboard + white fine ticket pad
            textures.bind(TexSlot.WOOD)
            drawLocalMesh(unitCube, 0.02f, -0.34f, 0.07f, 0.20f, 0.26f, 0.025f, Color(0xFF3E2723), rx = 58f)
            textures.bind(TexSlot.WHITE)
            drawLocalMesh(unitCube, 0.02f, -0.33f, 0.085f, 0.16f, 0.21f, 0.015f, Color(0xFFFDFBF7), rx = 58f)
            if (highDetail) {
                drawLocalMesh(unitCube, 0.02f, -0.24f, 0.075f, 0.07f, 0.028f, 0.022f, Color(0xFFC0C8D2), rx = 58f)
            }
        } else if (hasCarryBag) {
            textures.bind(TexSlot.FABRIC)
            drawLocalMesh(unitTorso, 0.045f, -0.42f, 0.02f, 0.17f, 0.26f, 0.24f, Color(0xFF1F9BA8), rz = 180f)
            if (highDetail) {
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCube, 0.045f, -0.285f, 0.06f, 0.014f, 0.11f, 0.014f, Color(0xFFD2A679), rz = 12f)
                drawLocalMesh(unitCube, 0.045f, -0.285f, -0.02f, 0.014f, 0.11f, 0.014f, Color(0xFFD2A679), rz = -12f)
                drawLocalMesh(unitCube, 0.125f, -0.41f, 0.02f, 0.014f, 0.045f, 0.065f, Color(0xFFFFD54F))
            }
        }
        pop()
        pop()

        // NECK & SCULPTED CRANIOMANDIBULAR HEAD (Socketed Eyes, Integrated Nose/Lips/Ears, Multi-Strand Hair)
        textures.bind(TexSlot.SKIN)
        val headIdleBob = sin(time * 2.4f + phaseOffset) * 2.5f
        val blinkPhase = (time + phaseOffset * 1.7f) % 4.6f
        val eyeBlinkY = if (blinkPhase < 0.13f) 0.15f else 1f
        val irisCol = if (isThief) Color(0xFF262A32) else Color(0xFF2D4B5A)
        pushChild(0f, 0.54f, 0f, rx = headIdleBob - leanForward * 0.4f, ry = headLookOffsetDeg)
        drawLocalMesh(unitLimb, 0f, 0.055f, 0f, 0.104f, 0.145f, 0.104f, skinCol, mat = MatId.SKIN_ORGANIC)
        drawLocalMesh(unitHumanHead, 0f, 0.228f, 0f, 0.254f, 0.305f, 0.254f, skinCol, mat = -1f)
        textures.bind(TexSlot.WHITE)
        if (highDetail) {
            // Socket-recessed eyes + lash line + iris + pupil + tiny catchlight
            drawLocalMesh(unitCube, -0.046f, 0.252f, 0.114f, 0.036f, 0.005f, 0.004f, Color(0xFF261E18), rz = 4f)
            drawLocalMesh(unitCube, 0.046f, 0.252f, 0.114f, 0.036f, 0.005f, 0.004f, Color(0xFF261E18), rz = -4f)
            drawLocalMesh(unitCube, -0.046f, 0.242f, 0.112f, 0.033f, 0.019f * eyeBlinkY, 0.004f, Color(0xFFFDFBF7))
            drawLocalMesh(unitCube, 0.046f, 0.242f, 0.112f, 0.033f, 0.019f * eyeBlinkY, 0.004f, Color(0xFFFDFBF7))
            if (eyeBlinkY > 0.5f) {
                drawLocalMesh(unitCylinderLow, -0.046f, 0.242f, 0.114f, 0.017f, 0.003f, 0.018f, irisCol, rx = 90f)
                drawLocalMesh(unitCylinderLow, 0.046f, 0.242f, 0.114f, 0.017f, 0.003f, 0.018f, irisCol, rx = 90f)
                drawLocalMesh(unitCylinderLow, -0.046f, 0.242f, 0.115f, 0.008f, 0.003f, 0.009f, Color(0xFF111317), rx = 90f)
                drawLocalMesh(unitCylinderLow, 0.046f, 0.242f, 0.115f, 0.008f, 0.003f, 0.009f, Color(0xFF111317), rx = 90f)
                drawLocalMesh(unitCube, -0.042f, 0.246f, 0.116f, 0.004f, 0.004f, 0.002f, Color.White)
                drawLocalMesh(unitCube, 0.050f, 0.246f, 0.116f, 0.004f, 0.004f, 0.002f, Color.White)
            }
            if (hasGlasses && !isThief) {
                val frameCol = Color(0xFF1E242B)
                drawLocalMesh(unitCube, 0f, 0.246f, 0.122f, 0.030f, 0.006f, 0.005f, frameCol)
                drawLocalMesh(unitCylinderLow, -0.046f, 0.242f, 0.121f, 0.048f, 0.005f, 0.030f, frameCol, rx = 90f)
                drawLocalMesh(unitCylinderLow, 0.046f, 0.242f, 0.121f, 0.048f, 0.005f, 0.030f, frameCol, rx = 90f)
            }
            // Sculpted angular eyebrows perched on brow ridge
            drawLocalMesh(unitCube, -0.046f, 0.266f, 0.118f, 0.040f, 0.008f, 0.006f, hairColor, rz = if (isThief) -10f else 4f)
            drawLocalMesh(unitCube, 0.046f, 0.266f, 0.118f, 0.040f, 0.008f, 0.006f, hairColor, rz = if (isThief) 10f else -4f)
        }

        // Integrated sculpted nose & lips on head mesh + animated speech accent / thief mask
        if (!isThief) {
            if (highDetail) {
                val talkMod = if (headLookOffsetDeg != 0f && !isMoving) 1f + abs(sin(time * 7.2f + phaseOffset)) * 0.65f else 1f
                drawLocalMesh(unitCube, 0f, 0.150f, 0.110f, 0.038f, 0.007f * talkMod, 0.006f, Color(0xFFB46455))
                drawLocalMesh(unitCube, 0f, 0.095f, 0.096f, 0.14f, 0.032f, 0.04f, shirtColor)
            }
        } else {
            // Thief domino eye mask & alert beacon
            drawLocalMesh(unitCube, 0f, 0.242f, 0.114f, 0.165f, 0.040f, 0.018f, Color(0xFF15181C))
            drawLocalMesh(unitCone, 0f, 0.56f + sin(time * 8f) * 0.03f, 0f, 0.10f, 0.16f, 0.10f, Color(0xFFE53935), rz = 180f, mat = MatId.EMISSIVE)
        }

        // Structured Multi-Strand Hair Cap + Layered Front Fringe
        drawLocalMesh(unitHairCap, 0f, 0.242f, -0.008f, 0.264f, 0.305f, 0.268f, hairColor, mat = -1f)
        if (highDetail) {
            drawLocalMesh(unitWedge, -0.035f, 0.335f, 0.055f, 0.14f, 0.068f, 0.135f, hairColor, rx = 14f, rz = -8f)
            drawLocalMesh(unitWedge, 0.045f, 0.330f, 0.058f, 0.12f, 0.062f, 0.130f, hairColor, rx = 16f, rz = 10f)
        }
        if (isPolice) {
            // Peaked Police Visor Cap with gold shield badge + alternating red/blue beacon
            drawLocalMesh(unitHairCap, 0f, 0.272f, 0f, 0.286f, 0.298f, 0.292f, Color(0xFF0E213D), mat = -1f)
            drawLocalMesh(unitCube, 0f, 0.305f, 0.140f, 0.228f, 0.018f, 0.155f, Color(0xFF111317), rx = 10f)
            drawLocalMesh(unitCube, 0f, 0.355f, 0.132f, 0.052f, 0.058f, 0.016f, Color(0xFFFFD54F))
            val flashRed = ((time * 5.2f).toInt() % 2) == 0
            drawLocalMesh(
                unitCone, 0f, 0.56f, 0f, 0.085f, 0.12f, 0.085f,
                if (flashRed) Color(0xFFFF2A2A) else Color(0xFF2979FF),
                rz = 180f,
                mat = MatId.EMISSIVE
            )
        } else if (hasCap && !isThief) {
            drawLocalMesh(unitHairCap, 0f, 0.260f, 0f, 0.278f, 0.295f, 0.285f, Color(0xFF1E5B68), mat = -1f)
            drawLocalMesh(unitCube, 0f, 0.298f, 0.132f, 0.220f, 0.016f, 0.145f, Color(0xFF174752), rx = 8f)
        } else if (!isThief && hairStyle == 1) {
            // Sleek tapered ponytail (non-spherical)
            drawLocalMesh(unitLimb, 0f, 0.272f, -0.132f, 0.072f, 0.050f, 0.072f, Color(0xFF1B5E63))
            drawLocalMesh(unitLimb, 0f, 0.175f, -0.150f, 0.082f, 0.19f, 0.068f, hairColor, rx = 14f)
        } else if (!isThief && hairStyle == 2) {
            // Structured layered bob with tailored side framing locks
            drawLocalMesh(unitWedge, -0.118f, 0.205f, 0.015f, 0.048f, 0.185f, 0.115f, hairColor, rz = 6f)
            drawLocalMesh(unitWedge, 0.118f, 0.205f, 0.015f, 0.048f, 0.185f, 0.115f, hairColor, rz = -6f)
            drawLocalMesh(unitCube, 0f, 0.195f, -0.108f, 0.242f, 0.195f, 0.065f, hairColor)
        }
        pop() // head
        pop() // torso
        pop() // pelvis
    }

    /**
     * Ultra-lightweight 7-primitive pedestrian for mid/far city sidewalk crowds (13m..42m).
     */
    private fun drawCrowdPersonLite(
        x: Float,
        z: Float,
        facingYawDeg: Float,
        walkSpeed: Float,
        shirtColor: Color,
        pantsColor: Color,
        hairColor: Color,
        time: Float,
        phaseOffset: Float
    ) {
        textures.bind(TexSlot.FABRIC)
        val stride = sin(time * 6.5f * walkSpeed + phaseOffset)
        val legAng = stride * 26f
        val armAng = -stride * 22f
        pushRoot(x, abs(cos(time * 6.5f * walkSpeed + phaseOffset)) * 0.03f, z, yawDeg = facingYawDeg)
        drawLocalMesh(unitLimb, -0.095f, 0.44f, 0f, 0.14f, 0.86f, 0.14f, pantsColor, rx = legAng)
        drawLocalMesh(unitLimb, 0.095f, 0.44f, 0f, 0.14f, 0.86f, 0.14f, pantsColor, rx = -legAng)
        drawLocalMesh(unitTorso, 0f, 1.15f, 0f, 0.36f, 0.54f, 0.22f, shirtColor)
        drawLocalMesh(unitLimb, -0.23f, 1.12f, 0f, 0.10f, 0.46f, 0.10f, shirtColor, rx = armAng)
        drawLocalMesh(unitLimb, 0.23f, 1.12f, 0f, 0.10f, 0.46f, 0.10f, shirtColor, rx = -armAng)
        textures.bind(TexSlot.SKIN)
        drawLocalMesh(unitHumanHead, 0f, 1.58f, 0f, 0.24f, 0.28f, 0.24f, COL_CROWD_SKIN, mat = -1f)
        textures.bind(TexSlot.WHITE)
        drawLocalMesh(unitHairCap, 0f, 1.60f, -0.01f, 0.25f, 0.27f, 0.25f, hairColor, mat = -1f)
        pop()
    }

    // =====================================================================
    // SCULPTED ARTICULATED BIRDS & COZY BREEDING CAGES
    // =====================================================================
    private fun drawBirdHabitat3D(
        hab: HabitatEntity,
        birds: List<CreatureEntity>,
        eggsHere: List<EggFryEntity>,
        time: Float,
        selected: Boolean,
        highDetail: Boolean,
        farLod: Boolean = false
    ) {
        val cx = hab.gridX.toFloat()
        val cz = hab.gridY.toFloat()
        val floorY = if (hab.zone.name == "UPSTAIRS") 4.13f else 0f
        val isAviary = hab.type.name.startsWith("AVIARY")
        val w = if (isAviary) 2.25f else 1.08f
        val h = if (isAviary) 2.25f else 1.18f
        val baseY = floorY + (if (isAviary) 0.0f else 0.92f)

        textures.bind(TexSlot.WOOD)
        if (!isAviary) {
            // Elegant 4-Leg Wooden Stand with Lower Storage Shelf
            val legOff = w * 0.38f
            for (sx in SIGN_PAIR) {
                for (sz in SIGN_PAIR) {
                    drawPrimitive(unitCylinderLow, cx + sx * legOff, floorY + 0.44f, cz + sz * legOff, 0.06f, 0.88f, 0.06f, Color(0xFF7D5D43), mat = MatId.WOOD)
                }
            }
            if (!farLod) {
                drawPrimitive(unitCube, cx, floorY + 0.22f, cz, w * 0.86f, 0.04f, w * 0.86f, Color(0xFF8C6B50), mat = MatId.WOOD)
            }
            drawPrimitive(unitCube, cx, floorY + 0.88f, cz, w * 1.02f, 0.07f, w * 1.02f, Color(0xFF9C7B5E), mat = MatId.WOOD)
        }

        val frameColor = if (selected) Color(0xFFE8A838) else Color(0xFFB8885C)
        val trayTint = if (hab.cleanliness < 45f) Color(0xFF9B7D56) else frameColor
        drawPrimitive(unitCube, cx, baseY + 0.06f, cz, w, 0.11f, w, trayTint, mat = MatId.WOOD)
        drawPrimitive(unitCube, cx, baseY + h * 0.98f, cz, w, 0.05f, w, frameColor, mat = MatId.WOOD)
        // Two tiered natural perches + forked branch accent inside aviaries
        val perchY = baseY + h * 0.44f
        val upperPerchY = baseY + h * 0.68f
        val upperPerchX = cx - w * 0.14f
        val upperPerchZ = cz + w * 0.20f
        drawPrimitive(unitCylinderLow, cx, perchY, cz, 0.042f, w * 0.86f, 0.042f, Color(0xFFC29B74), rotZ = 90f, mat = MatId.WOOD)
        if (!farLod) {
            drawPrimitive(unitCylinderLow, upperPerchX, upperPerchY, upperPerchZ, 0.036f, w * 0.46f, 0.036f, Color(0xFFC29B74), rotZ = 90f, mat = MatId.WOOD)
            if (isAviary) {
                drawPrimitive(unitCylinderLow, cx - w * 0.24f, baseY + 0.62f, cz - w * 0.20f, 0.14f, 1.24f, 0.14f, Color(0xFF845B3E), mat = MatId.WOOD)
                drawPrimitive(unitCylinderLow, cx - w * 0.12f, baseY + 1.25f, cz - w * 0.12f, 0.09f, 0.68f, 0.09f, Color(0xFF845B3E), rotZ = -34f, mat = MatId.WOOD)
            }
        }

        if (highDetail) {
            // Hanging Swing Toy gently swaying!
            val swingDeg = sin(time * 1.9f + cx) * 6f
            pushRoot(cx + w * 0.24f, baseY + h * 0.96f, cz - w * 0.16f, rollDeg = swingDeg)
            drawLocalMesh(unitCylinderLow, -0.10f, -0.18f, 0f, 0.016f, 0.36f, 0.016f, Color(0xFFD4AF37))
            drawLocalMesh(unitCylinderLow, 0.10f, -0.18f, 0f, 0.016f, 0.36f, 0.016f, Color(0xFFD4AF37))
            drawLocalMesh(unitCylinderLow, 0f, -0.35f, 0f, 0.034f, 0.24f, 0.034f, Color(0xFFE07A5F), rz = 90f, mat = MatId.WOOD)
            pop()

            // Hanging Brass Bell & Millet Spray Charm inside cage
            textures.bind(TexSlot.WHITE)
            val bellDeg = sin(time * 2.4f + cz) * 5f
            pushRoot(cx - w * 0.28f, baseY + h * 0.94f, cz + w * 0.22f, rollDeg = bellDeg)
            drawLocalMesh(unitCylinderLow, 0f, -0.10f, 0f, 0.014f, 0.20f, 0.014f, Color(0xFFD4AF37))
            drawLocalMesh(unitCone, 0f, -0.22f, 0f, 0.095f, 0.095f, 0.095f, Color(0xFFE8B948))
            drawLocalMesh(unitSphereLow, 0f, -0.27f, 0f, 0.036f, 0.036f, 0.036f, Color(0xFFE07A5F))
            pop()
        }

        // Wooden Nest Box (Yuvalık) when breeding cage or eggs exist!
        val r = w * 0.46f
        textures.bind(TexSlot.WOOD)
        if (!farLod && (hab.type == HabitatType.CAGE_BREEDER || eggsHere.isNotEmpty())) {
            drawPrimitive(unitCube, cx - r - 0.14f, baseY + h * 0.56f, cz, 0.30f, 0.34f, 0.32f, Color(0xFFD2A679), mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCylinderLow, cx - r + 0.02f, baseY + h * 0.60f, cz, 0.10f, 0.04f, 0.10f, Color(0xFF2B1D14), rotZ = 90f)
            if (highDetail) {
                val eggCap = eggsHere.size.coerceAtMost(3)
                for (eIdx in 0 until eggCap) {
                    drawPrimitive(unitSphereLow, cx - r + 0.18f + eIdx * 0.10f, baseY + 0.16f, cz - 0.15f, 0.09f, 0.11f, 0.085f, Color(0xFFFFF8EE))
                }
            }
            textures.bind(TexSlot.WOOD)
        }

        // Batched Brass/Gold Cage Pillars, Wire Bars, Horizontal Rings, Dome Ribs & Finial Ring (1 draw call!)
        textures.bind(TexSlot.WHITE)
        val barCol = if (selected) Color(0xFFFFD54F) else Color(0xFFD4AF37)
        drawPrimitive(if (isAviary) unitCageWiresAviary else unitCageWiresRegular, cx, baseY, cz, 1f, 1f, 1f, barCol)
        if (!farLod) {
            // Seed bowl with visual millet level reflecting hab.foodLevel
            val foodFrac = (hab.foodLevel / 100f).coerceIn(0f, 1f)
            drawPrimitive(unitCylinderLow, cx - r * 0.55f, baseY + 0.20f, cz + r * 0.55f, 0.18f, 0.13f, 0.18f, Color(0xFFE8A838))
            if (highDetail && foodFrac > 0.08f) {
                drawPrimitive(unitCylinderLow, cx - r * 0.55f, baseY + 0.21f + foodFrac * 0.03f, cz + r * 0.55f, 0.14f, 0.02f + foodFrac * 0.04f, 0.14f, Color(0xFFD2A64F))
            }
            // Mounted Water Drinker Bottle (Suluk) with visible water fill reflecting hab.waterFreshness
            val waterFrac = (hab.waterFreshness / 100f).coerceIn(0f, 1f)
            drawPrimitive(unitCylinderLow, cx + r * 0.54f, baseY + h * 0.34f, cz + r * 0.96f, 0.072f, 0.22f, 0.072f, Color(0xFFD9EEF2), alpha = 0.55f)
            if (highDetail) {
                if (waterFrac > 0.08f) {
                    val fillH = 0.20f * waterFrac
                    drawPrimitive(unitCylinderLow, cx + r * 0.54f, baseY + h * 0.34f - (0.20f - fillH) * 0.5f, cz + r * 0.96f, 0.062f, fillH, 0.062f, Color(0xFF47C5CA), alpha = 0.90f)
                }
                drawPrimitive(unitCube, cx + r * 0.54f, baseY + h * 0.22f, cz + r * 0.88f, 0.07f, 0.05f, 0.10f, Color(0xFFE8EEF2))
                if (hab.hasCuttlebone) {
                    drawPrimitive(unitCube, cx + r * 0.92f, baseY + h * 0.48f, cz + 0.12f, 0.03f, 0.16f, 0.07f, Color(0xFFFAF6EE))
                }
            }
            if (hab.hasBath) {
                textures.bind(TexSlot.WATER)
                drawPrimitive(unitCylinderLow, cx + r * 0.5f, baseY + 0.15f, cz - r * 0.45f, 0.28f, 0.08f, 0.28f, Color(0xFF7BE8F0), mat = MatId.WATER)
            }
        }

        if (hab.isCovered) {
            textures.bind(TexSlot.FABRIC)
            drawPrimitive(unitCube, cx, baseY + h * 0.54f, cz, w * 0.95f, h * 0.86f, w * 0.95f, Color(0xFF23344A))
            return
        }

        // Sculpted Articulated 3D Birds with Swept Cambered Wings & Fanned Crests!
        val birdDrawCap = if (farLod) minOf(birds.size, 2) else birds.size
        for (idx in 0 until birdDrawCap) {
            val bird = birds[idx]
            val sp = SpeciesCatalog.birdById(bird.speciesId)
            val morph = SpeciesCatalog.morphById(bird.morphOrVariantId)
            val anim = animStates.getOrPut(bird.id) { CreatureAnimState() }

            val onUpperPerch = !bird.isFreeFlying && (idx % 2 == 1)
            val rawBx = cx + (bird.posX - 0.5f) * (w * 0.68f)
            val bx = if (onUpperPerch) {
                rawBx.coerceIn(upperPerchX - w * 0.18f, upperPerchX + w * 0.18f)
            } else rawBx
            val bz = when {
                bird.isFreeFlying -> cz + sin(time * 1.4f + idx * 1.9f) * (w * 0.26f)
                onUpperPerch -> upperPerchZ
                else -> cz + ((idx % 3) - 1) * 0.025f
            }
            val flightArc = if (bird.isFreeFlying) sin(time * 4.2f + idx) * 0.22f + 0.26f else 0f
            val perchHop = if (!bird.isFreeFlying && abs(bird.velX) > 0.02f) abs(sin(time * 9f + idx)) * 0.03f else 0f
            val s = 0.145f * sp.sizeScale * (if (bird.growthStage == 0) 0.68f else 1f)
            val targetPerchY = if (onUpperPerch) upperPerchY else perchY
            val by = if (bird.isFreeFlying) baseY + h * 0.56f + flightArc else targetPerchY + s * 0.68f + perchHop

            val vz = if (bird.isFreeFlying) cos(time * 1.4f + idx * 1.9f) * 0.28f else 0f
            val targetYaw = Math.toDegrees(atan2(-vz.toDouble(), bird.velX.toDouble())).toFloat()
            if (!anim.initialized) {
                anim.headingDeg = targetYaw
                anim.initialized = true
            } else {
                anim.headingDeg = lerpAngleDeg(anim.headingDeg, targetYaw, 0.14f)
            }
            val preenTilt = if (!bird.isFreeFlying && ((time + idx * 2.1f) % 9f) < 1.1f) 10f else 0f
            val chestLiftDeg = (if (bird.isFreeFlying) -8f else 26f) + preenTilt
            val breathe = 1f + sin(time * 4.4f + idx) * 0.032f

            pushRoot(bx, by, bz, yawDeg = anim.headingDeg, rollDeg = chestLiftDeg)

            // Sculpted gripping avian legs + 4-toe clawed talons wrapping onto perch
            if (highDetail && !bird.isFreeFlying) {
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitBirdTalons, 0f, -s * 0.56f, s * 0.18f, s * 0.36f, s * 0.72f, s * 0.36f, Color(0xFFD89B6B), rz = -chestLiftDeg)
                drawLocalMesh(unitBirdTalons, 0f, -s * 0.56f, -s * 0.18f, s * 0.36f, s * 0.72f, s * 0.36f, Color(0xFFD89B6B), rz = -chestLiftDeg)
            }

            // Sculpted Feathered Torso + Belly Breast Patch + Collar Accent
            textures.bind(TexSlot.FEATHER)
            drawLocalMesh(unitBirdBody, 0f, 0f, 0f, s * 1.75f, s * 1.15f * breathe, s * 1.05f * breathe, morph.bodyColor, mat = -1f)
            if (highDetail) {
                drawLocalMesh(unitBirdBody, s * 0.12f, -s * 0.14f, 0f, s * 1.12f, s * 0.78f * breathe, s * 0.86f, morph.bellyColor, mat = -1f)
                if (sp.id == "lovebird" || sp.id == "budgie" || sp.id == "gouldian" || sp.id == "sun_conure" || sp.id == "lorikeet" || sp.id == "rosella" || sp.id == "senegal_parrot") {
                    drawLocalMesh(unitSphereLow, s * 0.42f, s * 0.20f, 0f, s * 0.64f, s * 0.34f, s * 0.64f, morph.cheekColor, mat = MatId.SKIN_ORGANIC)
                }
            }

            // Fanned 7-Feather Tail Rectrices (main spine + outer spread coverts)
            val tailBob = sin(time * 3.2f + idx) * 6f
            drawLocalMesh(unitTailFin, -s * 0.65f, -s * 0.06f, 0f, s * 1.05f * sp.tailLength, s * 0.36f, s * 0.44f, morph.wingColor, ry = 0f, rz = -14f + tailBob, mat = -1f)
            if (highDetail) {
                drawLocalMesh(unitTailFin, -s * 0.62f, -s * 0.04f, s * 0.08f, s * 0.88f * sp.tailLength, s * 0.28f, s * 0.30f, morph.bellyColor, ry = 10f, rz = -12f + tailBob, mat = -1f)
            }

            // Cambered 8-Feather Avian Wings (Folded, Flying, or Happy Wing Stretch!)
            val stretchPhase = (time + idx * 3.1f) % 11.5f
            val wingStretch = if (!bird.isFreeFlying && stretchPhase < 0.72f) sin(stretchPhase / 0.72f * 3.14159f) * 28f else 0f
            val flap = if (bird.isFreeFlying) sin(time * 20f + idx) * 44f else sin(time * 3f + idx) * 3f + wingStretch
            val wingSpreadZ = if (bird.isFreeFlying || wingStretch > 8f) s * 1.25f else s * 0.46f
            val wingSpreadX = if (bird.isFreeFlying) s * 1.15f else s * 1.08f
            val foldYaw = if (bird.isFreeFlying || wingStretch > 8f) -12f else -54f

            // +Z Wing
            pushChild(s * 0.12f, s * 0.14f, s * 0.42f, rx = flap + (if (bird.isFreeFlying) 0f else -12f), ry = foldYaw)
            drawLocalMesh(unitBirdWing, 0f, 0f, 0f, wingSpreadX, s * 1.05f, wingSpreadZ, morph.wingColor, mat = -1f)
            if (highDetail) {
                drawLocalMesh(unitBirdWing, s * 0.04f, s * 0.03f, 0f, wingSpreadX * 0.65f, s * 0.85f, wingSpreadZ * 0.72f, morph.bellyColor, mat = -1f)
            }
            pop()

            // -Z Wing (180 deg rx roll preserves CCW triangle winding with determinant +1)
            pushChild(s * 0.12f, s * 0.14f, -s * 0.42f, rx = 180f - flap + (if (bird.isFreeFlying) 0f else 12f), ry = -foldYaw)
            drawLocalMesh(unitBirdWing, 0f, 0f, 0f, wingSpreadX, s * 1.05f, wingSpreadZ, morph.wingColor, mat = -1f)
            if (highDetail) {
                drawLocalMesh(unitBirdWing, s * 0.04f, s * 0.03f, 0f, wingSpreadX * 0.65f, s * 0.85f, wingSpreadZ * 0.72f, morph.bellyColor, mat = -1f)
            }
            pop()

            // Articulated Sculpted Bird Head (Neck-Skull Profile + Blinking + Pecking + Catchlights + Two-Part Beak + Toucan Bill + Fanned Crest)
            val headLookY = if (!bird.isFreeFlying) sin(time * 2.1f + idx * 2.3f) * 24f else 0f
            val headTiltX = if (!bird.isFreeFlying) sin(time * 1.4f + idx) * 8f else 0f
            val peckPhase = (time + idx * 1.9f) % 6.2f
            val peckDip = if (!bird.isFreeFlying && bird.posX < 0.38f && hab.foodLevel > 8f && peckPhase < 1.2f) {
                abs(sin(peckPhase * 5.2f)) * 28f
            } else 0f
            val birdBlink = if (((time + idx * 1.3f) % 3.8f) < 0.11f) 0.2f else 1f
            pushChild(s * 0.56f, s * 0.44f, 0f, rx = headTiltX, ry = headLookY, rz = -chestLiftDeg * 0.65f - peckDip)
            drawLocalMesh(unitBirdHead, 0f, 0f, 0f, s * 0.94f, s * 0.88f, s * 0.82f, morph.bodyColor, mat = -1f)
            textures.bind(TexSlot.WHITE)
            if (highDetail) {
                drawLocalMesh(unitSphereLow, s * 0.04f, -s * 0.08f, s * 0.28f, s * 0.20f, s * 0.17f, s * 0.07f, morph.cheekColor)
                drawLocalMesh(unitSphereLow, s * 0.04f, -s * 0.08f, -s * 0.28f, s * 0.20f, s * 0.17f, s * 0.07f, morph.cheekColor)
                drawLocalMesh(unitSphereLow, s * 0.15f, s * 0.09f, s * 0.265f, s * 0.17f, s * 0.17f * birdBlink, s * 0.09f, Color.White)
                drawLocalMesh(unitSphereLow, s * 0.15f, s * 0.09f, -s * 0.265f, s * 0.17f, s * 0.17f * birdBlink, s * 0.09f, Color.White)
                if (birdBlink > 0.5f) {
                    drawLocalMesh(unitSphereLow, s * 0.17f, s * 0.09f, s * 0.295f, s * 0.105f, s * 0.105f, s * 0.08f, Color(0xFF111317))
                    drawLocalMesh(unitSphereLow, s * 0.17f, s * 0.09f, -s * 0.295f, s * 0.105f, s * 0.105f, s * 0.08f, Color(0xFF111317))
                    drawLocalMesh(unitSphereLow, s * 0.20f, s * 0.12f, s * 0.320f, s * 0.042f, s * 0.042f, s * 0.036f, Color.White)
                    drawLocalMesh(unitSphereLow, s * 0.20f, s * 0.12f, -s * 0.320f, s * 0.042f, s * 0.042f, s * 0.036f, Color.White)
                }
            }
            val isHookbill = sp.canTalk || sp.id == "lovebird" || sp.id == "rosella" || sp.id == "caique" || sp.id == "bourke_parakeet" || sp.id == "kakariki" || sp.id == "peach_conure" || sp.id == "indian_ringneck"
            if (sp.id == "toucan") {
                drawLocalMesh(unitToucanBill, s * 0.50f, s * 0.02f, 0f, s * 0.88f, s * 0.68f, s * 0.68f, Color(0xFFFF8F00), mat = -1f)
            } else if (sp.id == "kookaburra" || sp.id == "bee_eater" || sp.id == "european_roller") {
                drawLocalMesh(unitCone, s * 0.60f, -s * 0.02f, 0f, s * 0.24f, s * 0.68f, s * 0.22f, Color(0xFF3E2723), rz = -90f)
            } else if (isHookbill) {
                if (highDetail) {
                    val cereColor = if (bird.sex.name == "MALE") Color(0xFF3E8EDE) else Color(0xFFE7A1B0)
                    drawLocalMesh(unitSphereLow, s * 0.34f, s * 0.05f, 0f, s * 0.17f, s * 0.13f, s * 0.19f, cereColor)
                }
                val beakCol = if (sp.id == "hyacinth_macaw" || sp.id == "african_grey") Color(0xFF262A30) else if (sp.id == "indian_ringneck") Color(0xFFE11D48) else Color(0xFFF5A623)
                drawLocalMesh(unitHookBeak, s * 0.40f, -s * 0.02f, 0f, s * 0.42f, s * 0.38f, s * 0.28f, beakCol)
                if (highDetail) {
                    drawLocalMesh(unitCone, s * 0.37f, -s * 0.14f, 0f, s * 0.18f, s * 0.20f, s * 0.18f, Color(0xFFD68910), rz = -55f)
                }
            } else {
                drawLocalMesh(unitCone, s * 0.46f, -s * 0.02f, 0f, s * 0.22f, s * 0.34f, s * 0.22f, Color(0xFFFF9800), rz = -90f)
            }
            if (sp.hasCrest) {
                val crestRaise = 18f + sin(time * 2.8f + idx) * 8f + wingStretch * 0.4f
                val crestScale = if (sp.id == "umbrella_cockatoo") 1.35f else 1f
                drawLocalMesh(unitCone, -s * 0.04f, s * 0.48f, 0f, s * 0.09f * crestScale, s * 0.56f * crestScale, s * 0.07f * crestScale, morph.crestColor, rz = crestRaise + 12f)
                if (highDetail) {
                    drawLocalMesh(unitCone, -s * 0.10f, s * 0.46f, 0f, s * 0.08f * crestScale, s * 0.48f * crestScale, s * 0.06f * crestScale, morph.crestColor, rz = crestRaise + 26f)
                    drawLocalMesh(unitCone, -s * 0.16f, s * 0.42f, 0f, s * 0.07f * crestScale, s * 0.38f * crestScale, s * 0.06f * crestScale, morph.crestColor, rz = crestRaise + 40f)
                }
            }
            pop() // head
            pop() // bird root
        }
    }

    // =====================================================================
    // SCULPTED SWIMMING FISH, INVERTEBRATES & PLANTED AQUARIUMS
    // =====================================================================
    private fun drawAquaticHabitatOpaque(
        hab: HabitatEntity,
        fishList: List<CreatureEntity>,
        time: Float,
        selected: Boolean,
        highDetail: Boolean,
        farLod: Boolean = false
    ) {
        val cx = hab.gridX.toFloat()
        val cz = hab.gridY.toFloat()
        val floorY = if (hab.zone.name == "UPSTAIRS") 4.13f else 0f
        val isPond = hab.type.name.startsWith("POND")
        val w = if (isPond) 2.85f else 1.62f
        val d = if (isPond) 2.45f else 0.96f
        val h = if (isPond) 0.44f else 0.94f
        val baseY = floorY + (if (isPond) 0.0f else 0.84f)

        if (!isPond) {
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCube, cx, floorY + 0.42f, cz, w * 0.98f, 0.84f, d * 0.96f, Color(0xFF8C6B52), mat = MatId.WOOD)
            if (highDetail) {
                drawPrimitive(unitCube, cx - w * 0.24f, floorY + 0.40f, cz + d * 0.485f, w * 0.43f, 0.68f, 0.025f, Color(0xFF765640), mat = MatId.WOOD)
                drawPrimitive(unitCube, cx + w * 0.24f, floorY + 0.40f, cz + d * 0.485f, w * 0.43f, 0.68f, 0.025f, Color(0xFF765640), mat = MatId.WOOD)
                textures.bind(TexSlot.WHITE)
                drawPrimitive(unitCylinderLow, cx - 0.06f, floorY + 0.46f, cz + d * 0.51f, 0.018f, 0.14f, 0.018f, Color(0xFFD4AF37))
                drawPrimitive(unitCylinderLow, cx + 0.06f, floorY + 0.46f, cz + d * 0.51f, 0.018f, 0.14f, 0.018f, Color(0xFFD4AF37))
                textures.bind(TexSlot.WOOD)
            }
            drawPrimitive(unitCube, cx, floorY + 0.83f, cz, w * 1.03f, 0.05f, d * 1.02f, Color(0xFF634836), mat = MatId.WOOD)

            textures.bind(TexSlot.AQUASCAPE)
            drawPrimitive(unitCube, cx, baseY + h * 0.50f, cz - d * 0.44f, w * 0.94f, h * 0.86f, 0.025f, Color.White, mat = MatId.EMISSIVE)

            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCube, cx, baseY + h + 0.14f, cz, w * 0.88f, 0.05f, 0.14f, Color(0xFF263238))
            if (hab.lightOn) {
                drawPrimitive(unitCube, cx, baseY + h + 0.11f, cz, w * 0.82f, 0.03f, 0.09f, Color(0xFFD6FCFF), mat = MatId.EMISSIVE)
            }
            if (highDetail) {
                // Glass heater tube + filter intake sponge/uplift inside tank
                drawPrimitive(unitCylinderLow, cx + w * 0.39f, baseY + h * 0.50f, cz - d * 0.36f, 0.045f, h * 0.56f, 0.045f, Color(0xFF37474F))
                drawPrimitive(unitSphereLow, cx + w * 0.39f, baseY + h * 0.64f, cz - d * 0.33f, 0.026f, 0.026f, 0.026f, Color(0xFFFF7043), mat = MatId.EMISSIVE)
                drawPrimitive(unitCylinderLow, cx - w * 0.40f, baseY + h * 0.54f, cz - d * 0.36f, 0.040f, h * 0.66f, 0.040f, Color(0xFF455A64))
                drawPrimitive(unitCylinderLow, cx - w * 0.40f, baseY + 0.22f, cz - d * 0.36f, 0.088f, 0.18f, 0.088f, Color(0xFF263238))
            }
        } else {
            textures.bind(TexSlot.BRICK)
            val rimCol = if (hab.type == HabitatType.POND_JAPANESE_GARDEN) Color(0xFFB54434) else Color(0xFFB5ADA0)
            drawPrimitive(unitCube, cx, floorY + 0.18f, cz, w + 0.34f, 0.36f, d + 0.34f, rimCol, mat = MatId.MASONRY)
            if (!farLod) {
                drawPrimitive(unitSphereLow, cx - w * 0.45f, floorY + 0.34f, cz - d * 0.42f, 0.55f, 0.34f, 0.45f, Color(0xFFA6A096), mat = MatId.MASONRY)
                drawPrimitive(unitSphereLow, cx + w * 0.45f, floorY + 0.34f, cz + d * 0.42f, 0.50f, 0.32f, 0.48f, Color(0xFF969086), mat = MatId.MASONRY)
            }
        }

        textures.bind(TexSlot.WHITE)
        if (selected) {
            drawPrimitive(unitCube, cx, baseY + h + 0.03f, cz, w + 0.08f, 0.04f, d + 0.08f, Color(0xFF47C5CA), mat = MatId.EMISSIVE)
        }

        val subCol = when {
            hab.type == HabitatType.TANK_CORAL_REEF -> Color(0xFFF2EBDC)
            hab.type == HabitatType.TANK_PALUDARIUM -> Color(0xFF3E4C34)
            hab.substrateType == "BASALT" -> Color(0xFF272B38)
            hab.substrateType == "SOIL" -> Color(0xFF4B3529)
            hab.substrateType == "CORAL" -> Color(0xFFF2EBDC)
            else -> Color(0xFFE0C89E)
        }
        drawPrimitive(unitCube, cx, baseY + 0.07f, cz, w * 0.94f, 0.11f, d * 0.92f, subCol, mat = MatId.MASONRY)

        if (!farLod) {
            // Layered slate stone formation + multi-branch driftwood root (plus Coral Reef / Paludarium accents)
            drawPrimitive(unitSphereLow, cx - w * 0.24f, baseY + 0.22f, cz - d * 0.10f, 0.30f, 0.24f, 0.26f, if (hab.type == HabitatType.TANK_CORAL_REEF) Color(0xFFFF758F) else Color(0xFF666C75), mat = MatId.MASONRY)
            if (highDetail) {
                drawPrimitive(unitSphereLow, cx - w * 0.16f, baseY + 0.16f, cz - d * 0.16f, 0.20f, 0.15f, 0.18f, if (hab.type == HabitatType.TANK_CORAL_REEF) Color(0xFFFFA94D) else Color(0xFF7B828C), mat = MatId.MASONRY)
                drawPrimitive(unitSphereLow, cx - w * 0.32f, baseY + 0.15f, cz - d * 0.04f, 0.18f, 0.12f, 0.16f, if (hab.type == HabitatType.TANK_CORAL_REEF) Color(0xFF9C36B5) else Color(0xFF565B63), mat = MatId.MASONRY)
            }
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCylinderLow, cx + w * 0.16f, baseY + 0.24f, cz + d * 0.04f, 0.085f, 0.52f, 0.085f, Color(0xFF8C654C), rotZ = 54f, mat = MatId.WOOD)
            if (highDetail) {
                drawPrimitive(unitCylinderLow, cx + w * 0.06f, baseY + 0.34f, cz - d * 0.05f, 0.055f, 0.38f, 0.055f, Color(0xFF7D573F), rotZ = 24f, rotX = -18f, mat = MatId.WOOD)
                drawPrimitive(unitCylinderLow, cx + w * 0.24f, baseY + 0.28f, cz + d * 0.12f, 0.050f, 0.32f, 0.050f, Color(0xFF7D573F), rotZ = -32f, rotX = 16f, mat = MatId.WOOD)
            }

            // Lush Multi-Blade Leafy Aquatic Plants (cached CSV parsing, zero list alloc)
            textures.bind(TexSlot.FOLIAGE)
            val plantIds = plantIdCache.getOrPut(hab.plantsCsv) {
                hab.plantsCsv.split(",").filter { it.isNotBlank() }
            }
            val plantCount = minOf(if (highDetail) 4 else 2, plantIds.size)
            for (idx in 0 until plantCount) {
                val pDef = SpeciesCatalog.plantById(plantIds[idx]) ?: continue
                val px = cx + (idx - 1.5f) * (w * 0.20f)
                val sway = sin(time * 2.2f + idx) * 6f
                drawPrimitive(unitLeafCluster, px, baseY + 0.12f, cz - 0.05f, 0.52f, h * 0.62f, 0.52f, pDef.color, rotY = idx * 48f, rotZ = sway)
            }
        }

        // Sculpted Swimming Fish + Substrate-Crawling Snails, Crayfish, Axolotl & Shrimp!
        val fishDrawCap = if (farLod) minOf(fishList.size, 3) else fishList.size
        for (idx in 0 until fishDrawCap) {
            val fish = fishList[idx]
            val sp = SpeciesCatalog.fishById(fish.speciesId)
            val variant = SpeciesCatalog.variantById(fish.morphOrVariantId)
            val anim = animStates.getOrPut(fish.id) { CreatureAnimState() }

            val fx = cx + (fish.posX - 0.5f) * (w * 0.78f)
            val fz = cz + sin(time * (if (sp.isInvertebrate) 0.45f else 1.15f) + idx * 1.7f) * (d * 0.26f)
            val vz = cos(time * (if (sp.isInvertebrate) 0.45f else 1.15f) + idx * 1.7f) * (d * 0.26f) * (if (sp.isInvertebrate) 0.45f else 1.15f)
            val vx = fish.velX * 0.72f

            val targetYaw = Math.toDegrees(atan2(-vz.toDouble(), vx.toDouble())).toFloat()
            if (!anim.initialized) {
                anim.headingDeg = targetYaw
                anim.initialized = true
            } else {
                anim.headingDeg = lerpAngleDeg(anim.headingDeg, targetYaw, 0.15f)
            }

            val s = 0.14f * sp.sizeScale * (if (fish.growthStage == 0) 0.58f else 1f)

            if (sp.isInvertebrate) {
                val isSnail = sp.id == "nerite_snail" || sp.id == "mystery_snail"
                val fySub = baseY + 0.15f + (if (!isSnail) abs(sin(time * 2.6f + idx)) * 0.025f else 0f)
                pushRoot(fx, fySub, fz, yawDeg = anim.headingDeg)
                textures.bind(TexSlot.WHITE)
                if (isSnail) {
                    val shellCol = if (sp.id == "mystery_snail") Color(0xFFFACC15) else Color(0xFFC88A3E)
                    drawLocalMesh(unitFishBody, 0f, -s * 0.14f, 0f, s * 1.45f, s * 0.40f, s * 0.65f, Color(0xFFE7D3B4), mat = MatId.SKIN_ORGANIC)
                    drawLocalMesh(unitSnailShell, -s * 0.06f, s * 0.12f, 0f, s * 1.45f, s * 1.40f, s * 1.45f, shellCol, mat = -1f)
                    if (highDetail) {
                        drawLocalMesh(unitCapsule, s * 0.55f, s * 0.06f, s * 0.14f, s * 0.06f, s * 0.34f, s * 0.06f, Color(0xFFE7D3B4), rz = -42f)
                        drawLocalMesh(unitCapsule, s * 0.55f, s * 0.06f, -s * 0.14f, s * 0.06f, s * 0.34f, s * 0.06f, Color(0xFFE7D3B4), rz = -42f)
                    }
                } else if (sp.id == "blue_crayfish") {
                    val crayCol = Color(0xFF1D6CE0)
                    val clawCol = Color(0xFF3B82F6)
                    textures.bind(TexSlot.SCALES)
                    drawLocalMesh(unitShrimpBody, 0f, s * 0.08f, 0f, s * 1.65f, s * 1.28f, s * 1.45f, crayCol, mat = -1f)
                    textures.bind(TexSlot.WHITE)
                    drawLocalMesh(unitTailFin, -s * 0.78f, -s * 0.06f, 0f, s * 0.55f, s * 0.22f, s * 0.52f, clawCol, rx = 90f, mat = -1f)
                    drawLocalMesh(unitCapsule, s * 0.78f, s * 0.12f, s * 0.34f, s * 0.22f, s * 0.58f, s * 0.22f, clawCol, rz = -72f, ry = 18f)
                    drawLocalMesh(unitCapsule, s * 0.78f, s * 0.12f, -s * 0.34f, s * 0.22f, s * 0.58f, s * 0.22f, clawCol, rz = -72f, ry = -18f)
                } else {
                    val shrimpCol = when (sp.id) {
                        "cherry_shrimp" -> Color(0xFFE63946)
                        "redtail_shrimp" -> Color(0xFFDC2626)
                        else -> Color(0xFFC7D3CE)
                    }
                    textures.bind(TexSlot.SCALES)
                    drawLocalMesh(unitShrimpBody, 0f, s * 0.08f, 0f, s * 1.48f, s * 1.15f, s * 1.15f, shrimpCol, mat = -1f)
                    textures.bind(TexSlot.WHITE)
                    if (highDetail) {
                        drawLocalMesh(unitCapsule, s * 0.68f, s * 0.16f, s * 0.12f, s * 0.04f, s * 0.72f, s * 0.04f, shrimpCol, rz = -62f, ry = 18f)
                        drawLocalMesh(unitCapsule, s * 0.68f, s * 0.16f, -s * 0.12f, s * 0.04f, s * 0.72f, s * 0.04f, shrimpCol, rz = -62f, ry = -18f)
                        drawLocalMesh(unitSphereLow, s * 0.52f, s * 0.14f, s * 0.12f, s * 0.09f, s * 0.09f, s * 0.09f, Color.Black)
                        drawLocalMesh(unitSphereLow, s * 0.52f, s * 0.14f, -s * 0.12f, s * 0.09f, s * 0.09f, s * 0.09f, Color.Black)
                    }
                    drawLocalMesh(unitTailFin, -s * 0.70f, -s * 0.10f, 0f, s * 0.42f, s * 0.26f, s * 0.36f, shrimpCol, rx = 90f, mat = -1f)
                }
                pop()
                continue
            }

            if (sp.id == "dwarf_seahorse") {
                val fy = baseY + 0.20f + fish.posY * (h * 0.56f) + sin(time * 2.5f + idx) * 0.032f
                val seaCol = if (variant.id == "natural") Color(0xFFF59E0B) else variant.primaryColor
                val dorsalFlutter = sin(time * 18f + idx) * 28f
                pushRoot(fx, fy, fz, yawDeg = anim.headingDeg, rollDeg = sin(time * 1.9f + idx) * 6f)
                textures.bind(TexSlot.SCALES)
                drawLocalMesh(unitSeahorseMesh, 0f, 0f, 0f, s * 1.42f, s * 1.42f, s * 1.42f, seaCol, mat = -1f)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitSweptFin, -s * 0.16f, s * 0.12f, 0f, s * 0.34f, s * 0.42f, s * 0.08f, variant.finColor, ry = dorsalFlutter, rz = 90f, mat = -1f)
                if (highDetail) {
                    drawLocalMesh(unitSphereLow, s * 0.18f, s * 0.76f, s * 0.18f, s * 0.10f, s * 0.10f, s * 0.08f, Color.Black)
                    drawLocalMesh(unitSphereLow, s * 0.18f, s * 0.76f, -s * 0.18f, s * 0.10f, s * 0.10f, s * 0.08f, Color.Black)
                }
                pop()
                continue
            }

            if (sp.id == "axolotl") {
                val fy = baseY + 0.19f + fish.posY * (h * 0.40f)
                val wagDeg = sin(time * 6.5f + idx) * 20f
                val axoBody = if (variant.id == "natural") Color(0xFFFBCFE8) else variant.primaryColor
                val gillCol = Color(0xFFEC4899)
                pushRoot(fx, fy, fz, yawDeg = anim.headingDeg)
                textures.bind(TexSlot.SKIN)
                drawLocalMesh(unitFishBody, 0f, 0f, 0f, s * 1.95f, s * 0.68f, s * 0.80f, axoBody, mat = MatId.SKIN_ORGANIC)
                drawLocalMesh(unitSphereLow, s * 0.68f, s * 0.04f, 0f, s * 0.74f, s * 0.56f, s * 0.84f, axoBody, mat = MatId.SKIN_ORGANIC)
                textures.bind(TexSlot.WHITE)
                for (side in SIGN_PAIR) {
                    drawLocalMesh(unitCapsule, s * 0.52f, s * 0.16f, side * s * 0.48f, s * 0.09f, s * 0.42f, s * 0.09f, gillCol, rx = side * 42f, rz = -22f)
                    if (highDetail) {
                        drawLocalMesh(unitCapsule, s * 0.44f, s * 0.02f, side * s * 0.50f, s * 0.09f, s * 0.40f, s * 0.09f, gillCol, rx = side * 64f, rz = -18f)
                        drawLocalMesh(unitCapsule, s * 0.36f, -s * 0.10f, side * s * 0.46f, s * 0.08f, s * 0.36f, s * 0.08f, gillCol, rx = side * 80f, rz = -15f)
                        drawLocalMesh(unitCapsule, s * 0.25f, -s * 0.26f, side * s * 0.36f, s * 0.13f, s * 0.36f, s * 0.13f, axoBody, rx = side * 32f)
                        drawLocalMesh(unitCapsule, -s * 0.32f, -s * 0.26f, side * s * 0.36f, s * 0.13f, s * 0.36f, s * 0.13f, axoBody, rx = side * 32f)
                        drawLocalMesh(unitSphereLow, s * 0.86f, s * 0.12f, side * s * 0.28f, s * 0.10f, s * 0.10f, s * 0.08f, Color.Black)
                    }
                }
                drawLocalMesh(unitFlowingFin, -s * 0.92f, 0f, 0f, s * 1.25f, s * 0.62f, s * 0.14f, axoBody, ry = wagDeg, mat = -1f)
                pop()
                continue
            }

            val fy = baseY + 0.18f + fish.posY * (h * 0.62f)
            val puffMul = if (sp.id == "dwarf_puffer") 1f + sin(time * 2.2f + idx).coerceAtLeast(0f) * 0.16f else 1f
            val bodyTallness = when (sp.id) {
                "angelfish", "discus" -> 1.55f
                "flowerhorn" -> 1.22f
                "dwarf_puffer" -> 1.32f * puffMul
                "arowana" -> 0.72f
                else -> 0.95f
            }
            val bodyLength = when (sp.id) {
                "angelfish", "discus" -> 1.35f
                "dwarf_puffer" -> 1.38f * puffMul
                "arowana" -> 2.45f
                else -> 1.85f
            }
            val isDiscusShape = sp.id == "angelfish" || sp.id == "discus" || sp.id == "flowerhorn"
            val fishBodyMesh = if (isDiscusShape) unitDiscusBody else unitFishBody
            val wagDeg = sin(time * 10.5f + idx) * 26f
            val pectoralFlutter = sin(time * 8f + idx) * 22f
            val fishMat = if (variant.hasMetallicGlow || sp.id == "arowana" || sp.id == "glass_catfish") MatId.CLEARCOAT else MatId.SKIN_ORGANIC

            pushRoot(fx, fy, fz, yawDeg = anim.headingDeg, rollDeg = sin(time * 2.2f + idx) * 5f)

            // Anatomically Sculpted Fish Body (Fusiform or Compressed Discus) + Iridescent Material
            textures.bind(TexSlot.SCALES)
            drawLocalMesh(
                fishBodyMesh, 0f, 0f, 0f,
                s * bodyLength, s * bodyTallness, s * 0.72f * puffMul,
                if (sp.id == "glass_catfish") Color(0xFFD9F3F8) else variant.primaryColor,
                ry = sin(time * 10.5f + idx - 0.6f) * 4f,
                mat = fishMat
            )

            // Multi-tone dorsal crown & species-distinctive body stripes/spots
            textures.bind(TexSlot.WHITE)
            if (highDetail) {
                if (sp.id == "neon_tetra" || sp.id == "cardinal_tetra") {
                    drawLocalMesh(unitCapsule, s * 0.05f, s * 0.10f, 0f, s * 0.22f, s * bodyLength * 0.72f, s * 0.62f, Color(0xFF00E5FF), rz = 90f, mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCapsule, -s * 0.16f, -s * 0.08f, 0f, s * 0.20f, s * bodyLength * 0.56f, s * 0.56f, Color(0xFFFF1744), rz = 90f, mat = MatId.EMISSIVE)
                } else if (sp.id == "clownfish" || sp.id == "angelfish" || sp.id == "tiger_barb" || sp.id == "zebra_pleco") {
                    val bandCol = if (sp.id == "clownfish") Color.White else if (sp.id == "tiger_barb" || sp.id == "zebra_pleco") Color(0xFF18181B) else variant.secondaryColor
                    drawLocalMesh(unitCylinderLow, s * 0.12f, 0f, 0f, s * 0.22f, s * bodyTallness * 0.88f, s * 0.74f, bandCol, mat = fishMat)
                    drawLocalMesh(unitCylinderLow, -s * 0.22f, 0f, 0f, s * 0.18f, s * bodyTallness * 0.76f, s * 0.62f, bandCol, mat = fishMat)
                } else if (sp.id == "mandarin_dragonet") {
                    drawLocalMesh(unitCylinderLow, s * 0.14f, 0f, 0f, s * 0.24f, s * bodyTallness * 0.85f, s * 0.74f, Color(0xFF06B6D4), mat = MatId.EMISSIVE)
                    drawLocalMesh(unitCylinderLow, -s * 0.20f, 0f, 0f, s * 0.20f, s * bodyTallness * 0.78f, s * 0.70f, Color(0xFF3B82F6), mat = fishMat)
                } else if (sp.id == "dwarf_puffer") {
                    drawLocalMesh(unitSphereLow, -s * 0.10f, s * 0.18f, s * 0.28f, s * 0.20f, s * 0.18f, s * 0.10f, Color(0xFF2E3A23))
                    drawLocalMesh(unitSphereLow, -s * 0.10f, s * 0.18f, -s * 0.28f, s * 0.20f, s * 0.18f, s * 0.10f, Color(0xFF2E3A23))
                } else if (sp.id == "boesemani_rainbow") {
                    drawLocalMesh(unitSphereLow, s * 0.22f, 0f, 0f, s * 0.90f, s * bodyTallness * 0.84f, s * 0.74f, Color(0xFF1D4ED8), mat = fishMat)
                    drawLocalMesh(unitSphereLow, -s * 0.26f, 0f, 0f, s * 0.86f, s * bodyTallness * 0.78f, s * 0.68f, Color(0xFFF97316), mat = fishMat)
                } else if (sp.id == "harlequin_rasbora") {
                    drawLocalMesh(unitWedge, -s * 0.20f, 0f, 0f, s * 0.62f, s * bodyTallness * 0.65f, s * 0.74f, Color(0xFF1E293B), mat = fishMat)
                } else {
                    drawLocalMesh(unitSphereLow, -s * 0.06f, s * bodyTallness * 0.28f, 0f, s * bodyLength * 0.68f, s * bodyTallness * 0.34f, s * 0.56f, variant.secondaryColor, mat = fishMat)
                }
            }

            // Swept Dorsal, Anal & 12-Ray Pleated Flowing Caudal Veil Fins
            if (sp.finFlow >= 1.25f) {
                drawLocalMesh(unitFlowingFin, -s * 0.06f, s * bodyTallness * 0.44f, 0f, s * 0.85f * sp.finFlow, s * 0.62f * sp.finFlow, s * 0.16f, variant.secondaryColor, rz = -22f, mat = -1f)
            } else {
                drawLocalMesh(unitSweptFin, -s * 0.10f, s * bodyTallness * 0.36f, 0f, s * 0.68f, s * 0.48f * sp.finFlow, s * 0.16f, variant.secondaryColor, mat = -1f)
            }
            if (highDetail) {
                drawLocalMesh(unitSweptFin, -s * 0.14f, -s * bodyTallness * 0.32f, 0f, s * 0.46f, s * 0.32f * sp.finFlow, s * 0.12f, variant.finColor, rx = 180f, mat = -1f)
                drawLocalMesh(unitTailFin, s * 0.16f, -s * 0.06f, s * 0.24f, s * 0.38f, s * 0.26f, s * 0.04f, variant.finColor, ry = -45f + pectoralFlutter, mat = -1f)
                drawLocalMesh(unitTailFin, s * 0.16f, -s * 0.06f, -s * 0.24f, s * 0.38f, s * 0.26f, s * 0.04f, variant.finColor, ry = 45f - pectoralFlutter, mat = -1f)
            }

            if (sp.finFlow >= 1.15f) {
                drawLocalMesh(unitFlowingFin, -s * bodyLength * 0.44f, 0f, 0f, s * 1.12f * sp.finFlow, s * 1.08f * sp.finFlow, s * 0.18f, variant.finColor, ry = wagDeg, mat = -1f)
            } else {
                drawLocalMesh(unitTailFin, -s * bodyLength * 0.46f, 0f, 0f, s * 0.92f * sp.finFlow, s * 0.96f * sp.finFlow, s * 0.08f, variant.finColor, ry = wagDeg, mat = -1f)
            }

            // Species Head Traits + Gill Rim + Eye Catchlights
            if (highDetail) {
                if (sp.id == "goldfish_oranda" || sp.id == "flowerhorn") {
                    val humpCol = if (sp.id == "flowerhorn") Color(0xFFEC4899) else variant.secondaryColor
                    val humpScale = if (sp.id == "flowerhorn") 1.38f else 1f
                    drawLocalMesh(unitSphereLow, s * bodyLength * 0.34f, s * 0.30f * humpScale, 0f, s * 0.36f * humpScale, s * 0.28f * humpScale, s * 0.36f * humpScale, humpCol)
                }
                val eyeScale = if (sp.id == "goldfish_telescope") 1.55f else 1f
                drawLocalMesh(unitSphereLow, s * bodyLength * 0.31f, s * 0.10f, s * 0.21f, s * 0.17f * eyeScale, s * 0.17f * eyeScale, s * 0.09f * eyeScale, Color.White)
                drawLocalMesh(unitSphereLow, s * bodyLength * 0.31f, s * 0.10f, -s * 0.21f, s * 0.17f * eyeScale, s * 0.17f * eyeScale, s * 0.09f * eyeScale, Color.White)
                drawLocalMesh(unitSphereLow, s * bodyLength * 0.32f, s * 0.10f, s * 0.24f * eyeScale, s * 0.10f * eyeScale, s * 0.10f * eyeScale, s * 0.07f, Color.Black)
                drawLocalMesh(unitSphereLow, s * bodyLength * 0.32f, s * 0.10f, -s * 0.24f * eyeScale, s * 0.10f * eyeScale, s * 0.10f * eyeScale, s * 0.07f, Color.Black)
                drawLocalMesh(unitSphereLow, s * bodyLength * 0.34f, s * 0.13f, s * 0.27f * eyeScale, s * 0.04f, s * 0.04f, s * 0.04f, Color.White)
                drawLocalMesh(unitSphereLow, s * bodyLength * 0.34f, s * 0.13f, -s * 0.27f * eyeScale, s * 0.04f, s * 0.04f, s * 0.04f, Color.White)
                if (sp.id == "koi" || sp.id == "corydoras" || sp.id == "arowana") {
                    drawLocalMesh(unitCapsule, s * bodyLength * 0.50f, -s * 0.10f, s * 0.10f, s * 0.04f, s * 0.22f, s * 0.04f, variant.secondaryColor, rz = -55f)
                    drawLocalMesh(unitCapsule, s * bodyLength * 0.50f, -s * 0.10f, -s * 0.10f, s * 0.04f, s * 0.22f, s * 0.04f, variant.secondaryColor, rz = -55f)
                }
            }

            pop()
        }
    }

    private fun drawAquaticGlassAndBubbles(hab: HabitatEntity, time: Float, highDetail: Boolean = true) {
        val cx = hab.gridX.toFloat()
        val cz = hab.gridY.toFloat()
        val floorY = if (hab.zone.name == "UPSTAIRS") 4.13f else 0f
        val isPond = hab.type.name.startsWith("POND")
        val w = if (isPond) 2.85f else 1.62f
        val d = if (isPond) 2.45f else 0.96f
        val h = if (isPond) 0.44f else 0.94f
        val baseY = floorY + (if (isPond) 0.0f else 0.84f)

        textures.bind(TexSlot.WATER)
        val algaeMix = (hab.algaeLevel / 100f).coerceIn(0f, 1f)
        val baseWaterCol = if (hab.lightOn) Color(0xFF4CD6E4) else Color(0xFF1F7482)
        val waterCol = Color(
            red = baseWaterCol.red * (1f - algaeMix * 0.35f) + 0.35f * (algaeMix * 0.35f),
            green = baseWaterCol.green * (1f - algaeMix * 0.15f) + 0.72f * (algaeMix * 0.15f),
            blue = baseWaterCol.blue * (1f - algaeMix * 0.45f) + 0.30f * (algaeMix * 0.45f),
            alpha = 1f
        )
        drawPrimitive(unitCube, cx, baseY + h * 0.50f, cz, w * 0.92f, h * 0.78f, d * 0.90f, waterCol, alpha = 0.34f + algaeMix * 0.10f, mat = MatId.WATER)

        textures.bind(TexSlot.WHITE)
        if (!isPond) {
            val glassCol = if (algaeMix > 0.35f) Color(0xFF9CDCB0) else Color(0xFFBDEEFF)
            drawPrimitive(unitCube, cx, baseY + h * 0.52f, cz, w * 0.97f, h * 0.94f, d * 0.95f, glassCol, alpha = 0.20f + algaeMix * 0.10f, mat = MatId.GLASS)
        }

        if (!highDetail) return

        if (hab.hasAirStone || isPond) {
            for (b in 0 until 4) {
                val frac = ((time * 0.65f + b * 0.25f) % 1f)
                val by = baseY + 0.14f + frac * (h * 0.72f)
                val bx = cx + sin(time * 3f + b) * 0.08f
                drawPrimitive(unitSphereLow, bx, by, cz, 0.05f, 0.05f, 0.05f, Color.White, alpha = 0.62f, mat = MatId.GLASS)
            }
        }
        if (hab.hasAirStone || hab.hasFilter || isPond) {
            val surfY = baseY + h * (if (isPond) 0.88f else 0.89f)
            for (rIdx in 0 until 2) {
                val rFrac = (time * 0.52f + rIdx * 0.50f + (hab.id % 5) * 0.13f) % 1f
                val rad = 0.08f + rFrac * (if (isPond) 0.72f else 0.36f)
                val ringAlpha = (1f - rFrac) * 0.36f
                drawPrimitive(
                    unitCylinderLow,
                    cx + (if (rIdx == 0) -0.14f else 0.18f),
                    surfY,
                    cz,
                    rad,
                    0.008f,
                    rad,
                    Color(0xFFE0FAFF),
                    alpha = ringAlpha,
                    mat = MatId.GLASS
                )
            }
        }
    }

    private fun drawSkyBodyAndClouds(
        camX: Float,
        camZ: Float,
        lookX: Float,
        lookZ: Float,
        time: Float,
        isNight: Boolean,
        isSunset: Boolean,
        sunX: Float,
        sunY: Float,
        sunZ: Float,
        skyTintR: Float,
        skyTintG: Float,
        skyTintB: Float
    ) {
        GLES20.glDepthMask(false)
        val baseDome = when {
            isNight -> Color(0xFF182A46)
            isSunset -> Color(0xFFF6A578)
            else -> Color(0xFFAADDF6)
        }
        val domeTint = Color(
            red = (baseDome.red * skyTintR).coerceIn(0f, 1f),
            green = (baseDome.green * skyTintG).coerceIn(0f, 1f),
            blue = (baseDome.blue * skyTintB).coerceIn(0f, 1f),
            alpha = 1f
        )
        drawPrimitive(skyDome, camX, -2.5f, camZ, 1f, 1f, 1f, domeTint, mat = MatId.EMISSIVE)

        if (isNight) {
            for (st in 0 until 6) {
                val ang = st * 1.04f + 0.25f
                val dx = cos(ang) * 54f
                val dz = sin(ang) * 54f
                if (dx * lookX + dz * lookZ < -4f) continue
                val elev = 22f + (st % 4) * 7f
                val twinkle = 0.22f + 0.10f * sin(time * 2.5f + st * 1.7f)
                drawPrimitive(
                    unitSphereLow,
                    camX + dx,
                    elev,
                    camZ + dz,
                    twinkle,
                    twinkle,
                    twinkle,
                    Color(0xFFF3F6FF),
                    mat = MatId.EMISSIVE
                )
            }
            if (isVisible(camX + 22f, camZ + 38f, 8f, camX, camZ, lookX, lookZ, 145f)) {
                drawPrimitive(unitSphereLow, camX + 22f, 34f, camZ + 38f, 4.4f, 4.4f, 4.4f, Color(0xFF9EB5DB), mat = MatId.EMISSIVE)
                drawPrimitive(unitSphereLow, camX + 22f, 34f, camZ + 38f, 3.2f, 3.2f, 3.2f, Color(0xFFF3F6FF), mat = MatId.EMISSIVE)
            }
        } else {
            val sunWx = camX + sunX * 0.72f
            val sunWz = camZ + sunZ * 0.72f
            if (isVisible(sunWx, sunWz, 9f, camX, camZ, lookX, lookZ, 175f)) {
                val sunGlow = if (isSunset) Color(0xFFFF9E5E) else Color(0xFFFFECA6)
                val sunCore = if (isSunset) Color(0xFFFFC178) else Color(0xFFFFF4B8)
                drawPrimitive(unitSphereLow, sunWx, sunY, sunWz, 5.4f, 5.4f, 5.4f, sunGlow, mat = MatId.EMISSIVE)
                drawPrimitive(unitSphereLow, sunWx, sunY, sunWz, 3.8f, 3.8f, 3.8f, sunCore, mat = MatId.EMISSIVE)
            }
        }
        GLES20.glDepthMask(true)

        for (i in 0 until 6) {
            val cx = ((i * 22f + time * 0.42f) % 140f) - 70f + camX * 0.35f
            val cz = 18f + (i % 3) * 14f - 28f
            if (!isVisible(cx, cz, 9f, camX, camZ, lookX, lookZ, 145f)) continue
            val cy = 19.5f + (i % 2) * 3.2f
            val col = when {
                isNight -> Color(0xFF223045)
                isSunset -> Color(0xFFFAD0BA)
                else -> Color(0xFFFAFCFF)
            }
            drawPrimitive(unitSphereLow, cx, cy, cz, 5.4f, 1.85f, 2.9f, col, mat = MatId.EMISSIVE)
            drawPrimitive(unitSphereLow, cx + 2.2f, cy + 0.55f, cz + 0.4f, 3.5f, 1.65f, 2.2f, col, mat = MatId.EMISSIVE)
            drawPrimitive(unitSphereLow, cx - 2.1f, cy + 0.35f, cz - 0.3f, 3.2f, 1.45f, 2.1f, col, mat = MatId.EMISSIVE)
        }
    }

    private fun drawOpenOceanAndCityBeacons(
        camX: Float,
        camZ: Float,
        lookX: Float,
        lookZ: Float,
        currentCity: com.example.game.model.PlayableCityDef,
        time: Float
    ) {
        val seaCol = Color(0.90f * currentCity.skyTintR, 0.98f * currentCity.skyTintG, 1.0f * currentCity.skyTintB)
        textures.bind(TexSlot.WATER)
        // Infinite Open-Ocean Skirt seamlessly extending beyond the static world (-310..360, -310..118)
        val southMaxZ = maxOf(122f, camZ + 240f)
        if (southMaxZ > 118.2f) {
            val sx1 = camX - 245f
            val sx2 = camX + 245f
            drawPrimitive(
                unitCube,
                (sx1 + sx2) * 0.5f,
                -0.49f,
                (118.0f + southMaxZ) * 0.5f,
                sx2 - sx1,
                0.34f,
                southMaxZ - 118.0f,
                seaCol,
                mat = MatId.WATER
            )
        }
        val westMinX = minOf(-312f, camX - 240f)
        if (westMinX < -310.2f) {
            drawPrimitive(
                unitCube,
                (westMinX - 310.0f) * 0.5f,
                -0.49f,
                (camZ - 240f + 118.0f) * 0.5f,
                -310.0f - westMinX,
                0.34f,
                (118.0f - (camZ - 240f)).coerceAtLeast(20f),
                seaCol,
                mat = MatId.WATER
            )
        }
        val eastMaxX = maxOf(362f, camX + 240f)
        if (eastMaxX > 360.2f) {
            drawPrimitive(
                unitCube,
                (360.0f + eastMaxX) * 0.5f,
                -0.49f,
                (camZ - 240f + 118.0f) * 0.5f,
                eastMaxX - 360.0f,
                0.34f,
                (118.0f - (camZ - 240f)).coerceAtLeast(20f),
                seaCol,
                mat = MatId.WATER
            )
        }
        val northMinZ = minOf(-312f, camZ - 240f)
        if (northMinZ < -310.2f) {
            drawPrimitive(
                unitCube,
                25f,
                -0.49f,
                (northMinZ - 310.0f) * 0.5f,
                670f,
                0.34f,
                -310.0f - northMinZ,
                seaCol,
                mat = MatId.WATER
            )
        }

        // Distant Coastal City Harbor Beacons & Skylines across the open sea
        textures.bind(TexSlot.WHITE)
        for (cand in CityAndChainCatalog.playableCities) {
            if (cand.id == currentCity.id) continue
            val relX = cand.seaWorldX - currentCity.seaWorldX
            val relZ = cand.seaWorldZ - currentCity.seaWorldZ
            if (!isVisible(relX, relZ, 26f, camX, camZ, lookX, lookZ, 235f)) continue
            val accent = when (cand.id) {
                "IZMIR" -> Color(0xFF29B6F6)
                "ANTALYA" -> Color(0xFFFFB300)
                "TOKYO" -> Color(0xFFE040FB)
                "MIAMI" -> Color(0xFF26D07C)
                "DUBAI" -> Color(0xFFFFD54F)
                else -> Color(0xFF00E5FF)
            }
            drawPrimitive(unitCylinder, relX, 0.25f, relZ, 24f, 0.7f, 24f, Color(0xFF455A64))
            drawPrimitive(unitCube, relX - 4.5f, 8.5f, relZ - 2.0f, 4.2f, 17f, 4.2f, Color(0xFFECEFF1))
            drawPrimitive(unitCube, relX + 4.5f, 11.0f, relZ + 1.5f, 4.5f, 22f, 4.5f, Color(0xFFCFD8DC))
            drawPrimitive(unitCylinder, relX, 18.0f, relZ, 1.4f, 36f, 1.4f, accent, mat = MatId.EMISSIVE)
            val orbY = 38.0f + sin(time * 2.5f) * 0.9f
            drawPrimitive(unitSphere, relX, orbY, relZ, 3.4f, 3.4f, 3.4f, Color(0xFFFFD54F), mat = MatId.EMISSIVE)
        }
    }

    private fun drawHarborBoatsAndBeacon(
        time: Float,
        camX: Float,
        camZ: Float,
        lookX: Float,
        lookZ: Float,
        isNight: Boolean,
        isSunset: Boolean,
        waveAmpMul: Float = 1f,
        drawScale: Float = 1f
    ) {
        // Floating Pier Boat Dock Buoy & Boarding Marker beside Pier T-Head (12.6, 24.5)
        if (isVisible(12.6f, 24.5f, 4.0f, camX, camZ, lookX, lookZ, 54f * drawScale)) {
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCube, 11.2f, 0.14f, 24.5f, 2.2f, 0.30f, 3.8f, Color(0xFFA0744F), mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCylinder, 12.6f, -0.02f, 24.5f, 1.9f, 0.08f, 1.9f, Color(0xFF26D07C), mat = MatId.EMISSIVE)
            drawPrimitive(unitSphereLow, 12.6f, 1.45f + sin(time * 3.0f) * 0.10f, 24.5f, 0.38f, 0.38f, 0.38f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
            drawVehicle3D(VehicleType.SPEEDBOAT, 15.6f, -0.15f + sin(time * 2.1f) * 0.04f * waveAmpMul, 24.5f, yawDeg = 180f, time = time, highDetail = isWithinDistSq(15.6f, 24.5f, camX, camZ, 324f * drawScale))
        }

        // Bobbing Fishing Trawler (clear of extended Pier trunk & T-head dock)
        if (isVisible(13.2f, 19.5f, 4.8f, camX, camZ, lookX, lookZ, 48f * drawScale)) {
            val bx = 13.2f
            val bz = 19.5f
            val rockZ = sin(time * 1.4f) * 3.5f * waveAmpMul
            val bobY = -0.18f + sin(time * 2.1f) * 0.05f * waveAmpMul
            textures.bind(TexSlot.METAL_PANEL)
            drawPrimitive(unitBoatHull, bx, bobY + 0.08f, bz, 2.45f, 0.92f, 4.95f, Color(0xFFF2ECE1), rotZ = rockZ, mat = -1f)
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitCylinder, bx, bobY + 1.35f, bz - 0.6f, 0.10f, 2.2f, 0.10f, Color(0xFF8C6D53), rotZ = rockZ, mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCube, bx, bobY + 0.58f, bz + 0.35f, 1.35f, 0.78f, 1.45f, Color(0xFFE07A5F), rotZ = rockZ, mat = MatId.CLEARCOAT)
            drawPrimitive(
                unitCube,
                bx,
                bobY + 0.65f,
                bz + 1.09f,
                0.85f,
                0.32f,
                0.04f,
                if (isNight || isSunset) Color(0xFFFFECA6) else Color(0xFF9AD9E6),
                rotZ = rockZ,
                mat = if (isNight || isSunset) MatId.EMISSIVE else MatId.GLASS
            )
        }

        // Harbor Sailboat at (21.5, 24.0) with sculpted hull, wind-curved sails & masthead pennant
        if (isVisible(21.5f, 24.0f, 5.2f, camX, camZ, lookX, lookZ, 50f * drawScale)) {
            val sx = 21.5f
            val sz = 24.0f
            val rock = sin(time * 1.15f + 1.2f) * 3.8f * waveAmpMul
            val bob = -0.14f + sin(time * 1.8f + 0.7f) * 0.06f * waveAmpMul
            textures.bind(TexSlot.WOOD)
            drawPrimitive(unitBoatHull, sx, bob + 0.10f, sz, 2.05f, 0.82f, 4.85f, Color(0xFFFAF6EE), rotZ = rock, mat = -1f)
            drawPrimitive(unitCylinder, sx, bob + 2.15f, sz, 0.09f, 4.1f, 0.09f, Color(0xFF7D5D43), rotZ = rock, mat = MatId.WOOD)
            drawPrimitive(unitCylinder, sx, bob + 0.92f, sz - 0.85f, 0.06f, 1.9f, 0.06f, Color(0xFF7D5D43), rotX = 90f, rotZ = rock, mat = MatId.WOOD)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitCarCabin, sx, bob + 0.44f, sz + 0.42f, 1.22f, 0.42f, 1.38f, Color(0xFFE8EEF2), rotZ = rock, mat = -1f)
            textures.bind(TexSlot.FABRIC)
            drawPrimitive(unitCurvedSail, sx + 0.10f, bob + 2.38f, sz - 0.88f, 0.48f, 2.80f, 1.75f, Color(0xFFFDFBF7), rotY = -7f, rotZ = rock)
            drawPrimitive(unitCurvedSail, sx - 0.08f, bob + 2.05f, sz + 0.92f, 0.38f, 2.15f, 1.38f, Color(0xFF28B5C4), rotY = 7f, rotZ = rock)
            textures.bind(TexSlot.WHITE)
            drawPrimitive(unitWedge, sx, bob + 4.18f, sz - 0.25f, 0.04f, 0.18f, 0.42f, Color(0xFFE53935), rotZ = rock, mat = MatId.EMISSIVE)
        }

        // Lighthouse glowing core orb (-24, 10.1, 32)
        if (isVisible(-24f, 32f, 5.0f, camX, camZ, lookX, lookZ, 58f * drawScale)) {
            textures.bind(TexSlot.WHITE)
            drawPrimitive(
                unitSphere,
                -24f,
                10.1f,
                32f,
                0.78f,
                0.78f,
                0.78f,
                if (isNight || isSunset) Color(0xFFFFEA8A) else Color(0xFFFFF8DC),
                mat = MatId.EMISSIVE
            )
        }

        // Gliding Harbor Seagulls soaring in gentle circles above the bay & pier
        if (!isNight) {
            for (g in 0 until 3) {
                val speed = 0.26f + g * 0.05f
                val ang = time * speed + g * 2.1f
                val rx = 7.5f + g * 2.5f
                val rz = 5.5f + g * 1.8f
                val gx = 9f + cos(ang) * rx
                val gz = 23f + sin(ang) * rz
                if (!isVisible(gx, gz, 3.5f, camX, camZ, lookX, lookZ, 52f * drawScale)) continue
                val gy = 9.2f + g * 0.9f + sin(time * 1.4f + g) * 0.35f
                val vx = -sin(ang) * rx
                val vz = cos(ang) * rz
                val gYaw = Math.toDegrees(atan2(-vz.toDouble(), vx.toDouble())).toFloat()
                val flap = sin(time * 5.2f + g * 1.6f) * 24f
                pushRoot(gx, gy, gz, yawDeg = gYaw, rollDeg = 8f)
                textures.bind(TexSlot.FEATHER)
                drawLocalMesh(unitBirdBody, 0f, 0f, 0f, 0.42f, 0.16f, 0.16f, Color(0xFFF6F9FC), mat = -1f)
                drawLocalMesh(unitTailFin, -0.22f, 0f, 0f, 0.22f, 0.06f, 0.14f, Color(0xFFDCE4EC), mat = -1f)
                pushChild(0.04f, 0.03f, 0.08f, rx = flap, ry = -12f)
                drawLocalMesh(unitBirdWing, 0f, 0f, 0f, 0.22f, 0.14f, 0.54f, Color(0xFFB0BEC5), mat = -1f)
                pop()
                pushChild(0.04f, 0.03f, -0.08f, rx = 180f - flap, ry = 12f)
                drawLocalMesh(unitBirdWing, 0f, 0f, 0f, 0.22f, 0.14f, 0.54f, Color(0xFFB0BEC5), mat = -1f)
                pop()
                drawLocalMesh(unitBirdHead, 0.22f, 0.04f, 0f, 0.16f, 0.14f, 0.13f, Color(0xFFF6F9FC), mat = -1f)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCone, 0.32f, 0.02f, 0f, 0.05f, 0.11f, 0.05f, Color(0xFFFF9800), rz = -90f)
                pop()
            }
        }
    }

    private fun drawSeaShipFleet(
        time: Float,
        camX: Float,
        camZ: Float,
        lookX: Float,
        lookZ: Float,
        waveAmpMul: Float,
        drawScale: Float,
        detailSqScale: Float
    ) {
        for (i in SEA_SHIP_ROUTES.indices) {
            val sr = SEA_SHIP_ROUTES[i]
            val dxSpan = sr.x2 - sr.x1
            val dzSpan = sr.z2 - sr.z1
            val len = sqrt(dxSpan * dxSpan + dzSpan * dzSpan).coerceAtLeast(1f)
            val prog = ((time * sr.speed + sr.phase) % len) / len
            val sx = sr.x1 + dxSpan * prog
            val sz = sr.z1 + dzSpan * prog
            if (!isVisible(sx, sz, 5.5f, camX, camZ, lookX, lookZ, 95f * drawScale)) continue
            val bobY = -0.16f + sin(time * 1.55f + i * 1.4f) * 0.06f * waveAmpMul
            val rollDeg = sin(time * 1.25f + i) * 2.4f * waveAmpMul
            drawVehicle3D(
                type = sr.vehicle,
                x = sx,
                y = bobY,
                z = sz,
                yawDeg = sr.yawDeg,
                time = time,
                highDetail = isWithinDistSq(sx, sz, camX, camZ, 576f * detailSqScale),
                rollDeg = rollDeg
            )
        }
    }

    private fun drawWeatherPrecipitation3D(
        weather: DynamicWeatherType,
        camX: Float,
        camY: Float,
        camZ: Float,
        lookX: Float,
        lookZ: Float,
        time: Float,
        cap: Int
    ) {
        val isSnow = weather == DynamicWeatherType.SNOW
        val isStorm = weather == DynamicWeatherType.STORM
        val fallSpeed = if (isSnow) 2.8f else if (isStorm) 17.5f else 12.5f
        val streakCol = if (isSnow) Color(0xFFF5F9FF) else Color(0xFFB3E5FC)
        val streakAlpha = if (isSnow) 0.78f else if (isStorm) 0.56f else 0.44f
        val slantZ = if (isSnow) 0f else if (isStorm) 18f else 9f
        textures.bind(TexSlot.WHITE)
        val anchorX = camX + lookX * 5.2f
        val anchorZ = camZ + lookZ * 5.2f
        val clusterMesh = if (isSnow) unitSnowCluster else unitRainCluster
        val period = 10.5f
        val layers = if (cap >= 44) 2 else 1
        for (layer in 0 until layers) {
            val layerPhase = (time * fallSpeed + layer * 4.2f) % period
            val baseY = camY + 5.25f - layerPhase
            val rotY = layer * 137f
            val driftX = if (isSnow) sin(time * 1.9f + layer * 1.7f) * 0.65f else if (isStorm) 0.25f else 0f
            drawPrimitive(clusterMesh, anchorX + driftX, baseY, anchorZ, 1f, 1f, 1f, streakCol, rotY = rotY, rotZ = slantZ, alpha = streakAlpha, mat = MatId.EMISSIVE)
            drawPrimitive(clusterMesh, anchorX + driftX, baseY - period, anchorZ, 1f, 1f, 1f, streakCol, rotY = rotY + 35f, rotZ = slantZ, alpha = streakAlpha, mat = MatId.EMISSIVE)
        }
    }

    private fun drawSandboxProp3D(
        tile: SandboxTileEntity,
        time: Float,
        isNight: Boolean,
        highDetail: Boolean = true,
        windStrength: Float = 0.5f
    ) {
        val x = tile.gridX.toFloat()
        val z = tile.gridY.toFloat()
        val item = SpeciesCatalog.sandboxById(tile.itemId) ?: return
        val windMul = 0.55f + windStrength
        when (tile.itemId) {
            "tree_sakura", "tree_olive", "tree_palm", "tree_lemon", "tree_jacaranda", "tree_wisteria" -> {
                val sway = sin(time * 1.6f + x) * 0.05f * windMul
                textures.bind(TexSlot.WOOD)
                // Tapered tree trunk + root flare + branch forks
                drawPrimitive(unitCylinder, x, 1.25f, z, 0.26f, 2.25f, 0.26f, Color(0xFF8A654B), mat = MatId.WOOD)
                if (highDetail) {
                    drawPrimitive(unitCylinderLow, x, 0.14f, z, 0.46f, 0.28f, 0.46f, Color(0xFF75533C), mat = MatId.WOOD)
                    drawPrimitive(unitCylinderLow, x + 0.28f, 2.22f, z + 0.12f, 0.13f, 0.85f, 0.13f, Color(0xFF8A654B), rotZ = -34f, mat = MatId.WOOD)
                    drawPrimitive(unitCylinderLow, x - 0.24f, 2.15f, z - 0.15f, 0.12f, 0.78f, 0.12f, Color(0xFF8A654B), rotZ = 30f, mat = MatId.WOOD)
                }
                textures.bind(TexSlot.FOLIAGE)
                drawPrimitive(unitLeafCluster, x + sway, 2.35f, z, 2.1f, 1.35f, 2.1f, item.primaryColor, mat = MatId.GRASS)
                textures.bind(TexSlot.GRASS)
                drawPrimitive(unitSphereLow, x + sway * 1.2f, 3.02f, z, 1.38f, 0.92f, 1.38f, item.primaryColor, mat = MatId.GRASS)
                if (highDetail) {
                    drawPrimitive(unitSphereLow, x + sway + 0.48f, 2.75f, z + 0.28f, 1.35f, 0.95f, 1.35f, if (tile.itemId == "tree_lemon") item.primaryColor else item.accentColor, mat = MatId.GRASS)
                    drawPrimitive(unitSphereLow, x + sway - 0.42f, 2.68f, z - 0.22f, 1.28f, 0.92f, 1.28f, item.primaryColor, mat = MatId.GRASS)
                    if (tile.itemId == "tree_lemon") {
                        textures.bind(TexSlot.WHITE)
                        drawPrimitive(unitSphereLow, x + 0.55f, 2.35f, z + 0.52f, 0.18f, 0.20f, 0.18f, Color(0xFFFDD835))
                        drawPrimitive(unitSphereLow, x - 0.45f, 2.48f, z + 0.40f, 0.18f, 0.20f, 0.18f, Color(0xFFFDD835))
                        drawPrimitive(unitSphereLow, x + 0.12f, 2.72f, z - 0.58f, 0.18f, 0.20f, 0.18f, Color(0xFFFDD835))
                    } else if (tile.itemId == "tree_wisteria") {
                        val clusterSwing = sway * 1.8f
                        drawPrimitive(unitCapsule, x + 0.55f + clusterSwing, 1.98f, z + 0.48f, 0.18f, 0.58f, 0.18f, item.accentColor, mat = MatId.GRASS)
                        drawPrimitive(unitCapsule, x - 0.48f + clusterSwing, 2.02f, z - 0.35f, 0.18f, 0.56f, 0.18f, item.primaryColor, mat = MatId.GRASS)
                    }
                }
            }
            "tree_pine" -> {
                val sway = sin(time * 1.3f + x) * 0.03f * windMul
                textures.bind(TexSlot.WOOD)
                drawPrimitive(unitCylinder, x, 1.10f, z, 0.30f, 2.20f, 0.30f, Color(0xFF5C4033), mat = MatId.WOOD)
                textures.bind(TexSlot.FOLIAGE)
                drawPrimitive(unitCone, x + sway, 1.95f, z, 2.05f, 1.55f, 2.05f, Color(0xFF235D3A), mat = MatId.GRASS)
                drawPrimitive(unitCone, x + sway * 1.2f, 2.75f, z, 1.62f, 1.35f, 1.62f, Color(0xFF2E6F40), mat = MatId.GRASS)
                if (highDetail) {
                    drawPrimitive(unitCone, x + sway * 1.4f, 3.45f, z, 1.12f, 1.10f, 1.12f, Color(0xFF3A824D), mat = MatId.GRASS)
                }
            }
            "decor_lantern" -> {
                textures.bind(TexSlot.WHITE)
                drawPrimitive(unitCylinderLow, x, 0.95f, z, 0.14f, 1.9f, 0.14f, Color(0xFF37474F))
                drawPrimitive(unitCube, x, 1.98f, z, 0.34f, 0.36f, 0.34f, Color(0xFFFFD54F), mat = if (isNight) MatId.EMISSIVE else MatId.STANDARD)
                if (highDetail) {
                    drawPrimitive(unitCone, x, 2.26f, z, 0.46f, 0.22f, 0.46f, Color(0xFF263238))
                }
            }
            "decor_zen_lantern" -> {
                textures.bind(TexSlot.BRICK)
                drawPrimitive(unitCylinderLow, x, 0.18f, z, 0.56f, 0.36f, 0.56f, item.primaryColor, mat = MatId.MASONRY)
                drawPrimitive(unitCylinderLow, x, 0.62f, z, 0.24f, 0.56f, 0.24f, item.primaryColor, mat = MatId.MASONRY)
                textures.bind(TexSlot.WHITE)
                drawPrimitive(unitCube, x, 1.02f, z, 0.38f, 0.32f, 0.38f, item.accentColor, mat = if (isNight) MatId.EMISSIVE else MatId.STANDARD)
                drawPrimitive(unitCone, x, 1.32f, z, 0.72f, 0.28f, 0.72f, Color(0xFF606870), mat = MatId.MASONRY)
            }
            "decor_solar_lamp" -> {
                textures.bind(TexSlot.WHITE)
                drawPrimitive(unitCylinderLow, x, 1.0f, z, 0.10f, 2.0f, 0.10f, item.primaryColor)
                drawPrimitive(unitCylinderLow, x, 2.08f, z, 0.32f, 0.14f, 0.32f, item.accentColor, mat = if (isNight) MatId.EMISSIVE else MatId.STANDARD)
                if (highDetail) {
                    drawPrimitive(unitCube, x, 2.18f, z, 0.42f, 0.05f, 0.42f, Color(0xFF1E3A5F))
                }
            }
            "decor_windmill" -> {
                textures.bind(TexSlot.WOOD)
                drawPrimitive(unitCylinder, x, 1.35f, z, 0.85f, 2.70f, 0.85f, item.primaryColor, mat = MatId.WOOD)
                drawPrimitive(unitCone, x, 2.95f, z, 1.05f, 0.68f, 1.05f, Color(0xFFD97706), mat = MatId.MASONRY)
                val rotSail = time * 68f * windMul
                pushRoot(x, 2.35f, z + 0.52f, rollDeg = rotSail)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCylinderLow, 0f, 0f, 0f, 0.22f, 0.22f, 0.18f, Color(0xFF3E2723), rx = 90f)
                drawLocalMesh(unitCube, 0f, 0f, 0.05f, 0.16f, 2.35f, 0.04f, item.accentColor)
                drawLocalMesh(unitCube, 0f, 0f, 0.05f, 2.35f, 0.16f, 0.04f, item.accentColor)
                pop()
            }
            "decor_feeding_bell" -> {
                val bellSwing = sin(time * 2.6f + x) * 9f * windMul
                textures.bind(TexSlot.WOOD)
                drawPrimitive(unitCylinderLow, x - 0.55f, 0.95f, z, 0.12f, 1.90f, 0.12f, item.primaryColor, mat = MatId.WOOD)
                drawPrimitive(unitCylinderLow, x + 0.55f, 0.95f, z, 0.12f, 1.90f, 0.12f, item.primaryColor, mat = MatId.WOOD)
                drawPrimitive(unitCube, x, 1.92f, z, 1.35f, 0.14f, 0.18f, item.primaryColor, mat = MatId.WOOD)
                pushRoot(x, 1.85f, z, rollDeg = bellSwing)
                textures.bind(TexSlot.WHITE)
                drawLocalMesh(unitCone, 0f, -0.32f, 0f, 0.36f, 0.40f, 0.36f, item.accentColor, mat = MatId.TILE)
                drawLocalMesh(unitSphereLow, 0f, -0.52f, 0f, 0.10f, 0.10f, 0.10f, Color(0xFFB45309))
                pop()
            }
            "decor_bonsai" -> {
                textures.bind(TexSlot.BRICK)
                drawPrimitive(unitCube, x, 0.32f, z, 0.85f, 0.64f, 0.85f, Color(0xFF78716C), mat = MatId.MASONRY)
                textures.bind(TexSlot.WOOD)
                drawPrimitive(unitCylinderLow, x, 0.86f, z, 0.14f, 0.55f, 0.14f, item.accentColor, rotZ = 14f, mat = MatId.WOOD)
                textures.bind(TexSlot.FOLIAGE)
                drawPrimitive(unitSphereLow, x - 0.14f, 1.24f, z, 0.72f, 0.34f, 0.68f, item.primaryColor, mat = MatId.GRASS)
                if (highDetail) {
                    drawPrimitive(unitSphereLow, x + 0.18f, 1.08f, z + 0.10f, 0.52f, 0.28f, 0.48f, item.primaryColor, mat = MatId.GRASS)
                }
            }
            "decor_pergola" -> {
                textures.bind(TexSlot.WOOD)
                for (sx in SIGN_PAIR) {
                    for (sz in SIGN_PAIR) {
                        drawPrimitive(unitCylinderLow, x + sx * 1.15f, 1.22f, z + sz * 1.15f, 0.14f, 2.44f, 0.14f, item.primaryColor, mat = MatId.WOOD)
                    }
                }
                for (b in -1..1) {
                    drawPrimitive(unitCube, x, 2.46f, z + b * 0.85f, 2.75f, 0.14f, 0.16f, item.primaryColor, mat = MatId.WOOD)
                }
                textures.bind(TexSlot.FOLIAGE)
                drawPrimitive(unitSphereLow, x + 0.55f, 2.58f, z, 1.15f, 0.28f, 1.65f, item.accentColor, mat = MatId.GRASS)
            }
            "pond_lotus_basin" -> {
                textures.bind(TexSlot.BRICK)
                drawPrimitive(unitCylinder, x, 0.22f, z, 1.55f, 0.44f, 1.55f, Color(0xFF94A3B8), mat = MatId.MASONRY)
                textures.bind(TexSlot.WATER)
                drawPrimitive(unitCylinderLow, x, 0.39f, z, 1.32f, 0.10f, 1.32f, item.primaryColor, mat = MatId.WATER)
                textures.bind(TexSlot.WHITE)
                drawPrimitive(unitSphereLow, x, 0.48f + sin(time * 2.2f + x) * 0.02f, z, 0.34f, 0.24f, 0.34f, item.accentColor)
            }
            "decor_lighthouse_mini" -> {
                textures.bind(TexSlot.WHITE)
                drawPrimitive(unitCylinder, x, 0.60f, z, 0.65f, 1.20f, 0.65f, Color(0xFFE63946))
                drawPrimitive(unitCylinder, x, 1.50f, z, 0.52f, 0.80f, 0.52f, Color(0xFFFDFBF7))
                drawPrimitive(unitCylinder, x, 2.10f, z, 0.42f, 0.42f, 0.42f, Color(0xFFFFD54F), mat = if (isNight) MatId.EMISSIVE else MatId.STANDARD)
                drawPrimitive(unitCone, x, 2.45f, z, 0.56f, 0.34f, 0.56f, Color(0xFF1E293B))
            }
            "decor_swing" -> {
                val swingRot = sin(time * 2.0f + x) * 14f
                textures.bind(TexSlot.WOOD)
                drawPrimitive(unitCylinderLow, x - 0.85f, 1.15f, z, 0.12f, 2.30f, 0.12f, Color(0xFF8D5524), mat = MatId.WOOD)
                drawPrimitive(unitCylinderLow, x + 0.85f, 1.15f, z, 0.12f, 2.30f, 0.12f, Color(0xFF8D5524), mat = MatId.WOOD)
                drawPrimitive(unitCylinderLow, x, 2.26f, z, 0.12f, 1.90f, 0.12f, Color(0xFF70421C), rotZ = 90f, mat = MatId.WOOD)
                pushRoot(x, 2.24f, z, pitchDeg = swingRot)
                if (highDetail) {
                    drawLocalMesh(unitCylinderLow, -0.42f, -0.78f, 0f, 0.03f, 1.56f, 0.03f, Color(0xFF37474F))
                    drawLocalMesh(unitCylinderLow, 0.42f, -0.78f, 0f, 0.03f, 1.56f, 0.03f, Color(0xFF37474F))
                }
                drawLocalMesh(unitCube, 0f, -1.56f, 0f, 0.96f, 0.10f, 0.44f, Color(0xFFD6894A), mat = MatId.WOOD)
                pop()
            }
            "decor_welcome_arch" -> {
                textures.bind(TexSlot.WOOD)
                drawPrimitive(unitCylinder, x - 0.95f, 1.25f, z, 0.16f, 2.50f, 0.16f, Color(0xFF7C5131), mat = MatId.WOOD)
                drawPrimitive(unitCylinder, x + 0.95f, 1.25f, z, 0.16f, 2.50f, 0.16f, Color(0xFF7C5131), mat = MatId.WOOD)
                drawPrimitive(unitCube, x, 2.52f, z, 2.25f, 0.24f, 0.34f, Color(0xFF8D5E38), mat = MatId.WOOD)
                textures.bind(TexSlot.FOLIAGE)
                drawPrimitive(unitSphereLow, x - 0.65f, 2.66f, z, 0.56f, 0.36f, 0.46f, Color(0xFFEC4899), mat = MatId.GRASS)
                drawPrimitive(unitSphereLow, x, 2.74f, z, 0.64f, 0.40f, 0.48f, Color(0xFF4CAF50), mat = MatId.GRASS)
                drawPrimitive(unitSphereLow, x + 0.65f, 2.66f, z, 0.56f, 0.36f, 0.46f, Color(0xFFF48FB1), mat = MatId.GRASS)
            }
            "decor_gazebo" -> {
                textures.bind(TexSlot.WOOD)
                for (sx in SIGN_PAIR) {
                    for (sz in SIGN_PAIR) {
                        drawPrimitive(unitCylinder, x + sx * 1.1f, 1.25f, z + sz * 1.1f, 0.16f, 2.5f, 0.16f, Color(0xFFAA7C56), mat = MatId.WOOD)
                    }
                }
                drawPrimitive(unitCylinder, x, 0.42f, z, 0.95f, 0.84f, 0.95f, Color(0xFFB88C64), mat = MatId.WOOD)
                textures.bind(TexSlot.BRICK)
                drawPrimitive(unitCone, x, 2.98f, z, 3.2f, 1.05f, 3.2f, Color(0xFFE0926E), mat = MatId.MASONRY)
            }
            "decor_fountain" -> {
                textures.bind(TexSlot.BRICK)
                drawPrimitive(unitCylinder, x, 0.25f, z, 1.65f, 0.5f, 1.65f, Color(0xFFDADFE2), mat = MatId.MASONRY)
                drawPrimitive(unitCylinder, x, 0.88f, z, 0.34f, 0.72f, 0.34f, Color(0xFFDADFE2), mat = MatId.MASONRY)
                textures.bind(TexSlot.WATER)
                drawPrimitive(unitCylinder, x, 0.54f, z, 1.35f, 0.14f, 1.35f, Color(0xFF60DCE6), mat = MatId.WATER)
                drawPrimitive(unitSphere, x, 1.35f + sin(time * 5.5f) * 0.08f, z, 0.32f, 0.42f, 0.32f, Color(0xFFB2F5FA), mat = MatId.WATER)
            }
            "bush_flower", "bush_lavender", "bamboo_grove", "lilypad_cluster", "bush_hibiscus" -> {
                textures.bind(TexSlot.GRASS)
                drawPrimitive(unitSphere, x, 0.45f, z, 1.05f, 0.88f, 1.05f, item.primaryColor, mat = MatId.GRASS)
                if (tile.itemId == "bush_hibiscus" && highDetail) {
                    textures.bind(TexSlot.WHITE)
                    drawPrimitive(unitSphereLow, x + 0.24f, 0.74f, z + 0.18f, 0.22f, 0.18f, 0.22f, item.accentColor)
                    drawPrimitive(unitSphereLow, x - 0.22f, 0.68f, z - 0.16f, 0.22f, 0.18f, 0.22f, item.accentColor)
                }
            }
            "pond_stream" -> {
                textures.bind(TexSlot.WATER)
                drawPrimitive(unitCube, x, 0.05f, z, 1.0f, 0.12f, 1.0f, Color(0xFF42C5D4), mat = MatId.WATER)
            }
            "decor_bench", "decor_parrot_stand", "decor_statue", "bridge_wood" -> {
                textures.bind(TexSlot.WOOD)
                drawPrimitive(unitCube, x, 0.42f, z, 1.15f, 0.50f, 0.60f, item.primaryColor, mat = MatId.WOOD)
            }
            else -> {
                if (item.createsHabitatType == null) {
                    textures.bind(TexSlot.TILE)
                    drawPrimitive(unitCube, x, 0.03f, z, 1.0f, 0.06f, 1.0f, item.primaryColor, mat = MatId.MASONRY)
                }
            }
        }
    }

    private fun drawFirstPersonHandViewmodel(state: WorldUiState) {
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT)
        Matrix.setIdentityM(viewMatrix, 0)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        if (uCamPosLoc >= 0) GLES20.glUniform3f(uCamPosLoc, 0f, 0f, 0f)

        textures.bind(TexSlot.WHITE)
        val activeVehicle = state.player.activeVehicle
        if (activeVehicle != VehicleType.NONE) {
            val speedRatio = (abs(state.vehicleSpeedMps) / activeVehicle.speedMps.coerceAtLeast(1f)).coerceIn(0f, 1.25f)
            val suspensionBump = state.walkBobY * 0.55f
            val pitchShiftY = (state.vehiclePitchDeg * 0.0045f).coerceIn(-0.045f, 0.045f)
            val vibe = (if (speedRatio > 0.04f) sin(state.simTimeSec * (16f + speedRatio * 12f)) * (0.003f + 0.006f * speedRatio) else 0f) +
                suspensionBump + pitchShiftY
            val steerNorm = state.vehicleSteerNorm.coerceIn(-1f, 1f)
            val bodyCol = activeVehicle.bodyColor
            val accentCol = activeVehicle.accentColor
            if (activeVehicle.isAircraft) {
                val trimCol = Color(0xFF141B24)
                val yokeDeg = -steerNorm * 42f
                val wingBankDeg = -steerNorm * 6.5f
                // Visible Aircraft Nose Cowling + Left/Right Swept Wingtips Ahead/Outside Window
                drawPrimitive(unitCube, 0f, -0.45f + vibe, -1.32f, 1.18f, 0.22f, 0.92f, bodyCol, rotX = 6f)
                drawPrimitive(unitCube, 0f, -0.35f + vibe, -1.35f, 0.14f, 0.03f, 0.86f, accentCol, rotX = 6f)
                drawPrimitive(unitCube, -1.36f, -0.22f + vibe, -1.16f, 0.92f, 0.05f, 0.34f, bodyCol, rotZ = wingBankDeg, rotY = -12f)
                drawPrimitive(unitCube, 1.36f, -0.22f + vibe, -1.16f, 0.92f, 0.05f, 0.34f, bodyCol, rotZ = wingBankDeg, rotY = 12f)
                drawPrimitive(unitCube, -1.80f, -0.21f + vibe, -1.10f, 0.07f, 0.05f, 0.09f, Color(0xFFFF3D00), rotZ = wingBankDeg, mat = MatId.EMISSIVE)
                drawPrimitive(unitCube, 1.80f, -0.21f + vibe, -1.10f, 0.07f, 0.05f, 0.09f, Color(0xFF00E676), rotZ = wingBankDeg, mat = MatId.EMISSIVE)

                // Canopy Side Pillars & Overhead Avionics Arch
                drawPrimitive(unitCube, -0.74f, 0.08f, -0.60f, 0.045f, 0.98f, 0.055f, trimCol, rotZ = -17f, rotX = -14f)
                drawPrimitive(unitCube, 0.74f, 0.08f, -0.60f, 0.045f, 0.98f, 0.055f, trimCol, rotZ = 17f, rotX = -14f)
                drawPrimitive(unitCube, 0f, 0.56f, -0.56f, 1.28f, 0.06f, 0.12f, trimCol)
                drawPrimitive(unitCube, 0f, 0.54f, -0.51f, 0.42f, 0.025f, 0.04f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)

                // Sculpted Avionics Console, Dual PFD/MFD Displays & Thrust Quadrant
                drawPrimitive(unitCube, 0f, -0.45f + vibe, -0.66f, 1.48f, 0.24f, 0.36f, Color(0xFF101720))
                drawPrimitive(unitCube, 0f, -0.32f + vibe, -0.64f, 1.24f, 0.16f, 0.04f, trimCol)
                drawPrimitive(unitCube, -0.26f, -0.31f + vibe, -0.61f, 0.28f, 0.10f, 0.02f, Color(0xFF0A1D2B))
                drawPrimitive(unitCube, -0.26f, -0.31f + vibe, -0.595f, 0.05f + 0.19f * speedRatio, 0.05f, 0.01f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
                drawPrimitive(unitCube, 0.22f, -0.31f + vibe, -0.61f, 0.26f, 0.10f, 0.02f, Color(0xFF0A1D2B))
                drawPrimitive(unitCube, 0.22f, -0.31f + vibe, -0.595f, 0.20f, 0.06f, 0.01f, accentCol, mat = MatId.EMISSIVE)
                drawPrimitive(unitCube, 0f, -0.31f + vibe, -0.60f, 0.12f, 0.08f, 0.02f, Color(0xFFFFB300), mat = MatId.EMISSIVE)
                // Thrust lever on right
                drawPrimitive(unitCube, 0.34f, -0.42f + vibe, -0.48f, 0.10f, 0.12f, 0.18f, Color(0xFF1F2A36))
                drawPrimitive(unitCylinder, 0.34f, -0.35f + vibe, -0.46f, 0.025f, 0.12f, 0.025f, Color(0xFFB0BEC5), rotX = -22f - speedRatio * 24f)

                // Bankable Pilot Control Yoke & Driver Hands
                val yokeY = -0.30f + vibe
                drawPrimitive(unitCylinder, 0f, -0.40f + vibe, -0.50f, 0.045f, 0.24f, 0.045f, Color(0xFF37474F), rotX = -15f)
                drawPrimitive(unitCube, 0f, yokeY, -0.48f, 0.44f, 0.048f, 0.048f, Color(0xFF263238), rotZ = yokeDeg)
                drawPrimitive(unitCube, -0.21f, yokeY, -0.48f, 0.045f, 0.12f, 0.045f, accentCol, rotZ = yokeDeg)
                drawPrimitive(unitCube, 0.21f, yokeY, -0.48f, 0.045f, 0.12f, 0.045f, accentCol, rotZ = yokeDeg)
                val yokeRad = yokeDeg * DEG_TO_RAD
                val hyOff = sin(yokeRad) * 0.20f
                val hxSpan = cos(yokeRad) * 0.20f
                textures.bind(TexSlot.SKIN)
                drawPrimitive(unitHand, -hxSpan, yokeY - hyOff, -0.46f, 0.075f, 0.115f, 0.070f, Color(0xFFE7BA92), rotX = -62f, mat = -1f)
                drawPrimitive(unitHand, hxSpan, yokeY + hyOff, -0.46f, 0.075f, 0.115f, 0.070f, Color(0xFFE7BA92), rotX = -62f, rotY = 180f, mat = -1f)
            } else if (activeVehicle.isWatercraft) {
                // 1st-Person Watercraft Helm, Marine Sonar & Bow Deck View!
                val helmDeg = -steerNorm * 75f
                val waveRoll = sin(state.simTimeSec * 2.2f) * 1.4f
                drawPrimitive(unitCube, 0f, -0.48f + vibe, -1.45f, 1.38f, 0.14f, 1.10f, bodyCol, rotX = 4f, rotZ = waveRoll)
                drawPrimitive(unitCube, 0f, -0.40f + vibe, -1.42f, 0.18f, 0.03f, 1.02f, accentCol, rotX = 4f, rotZ = waveRoll)
                drawPrimitive(unitCube, 0f, -0.44f + vibe, -0.68f, 1.46f, 0.26f, 0.36f, Color(0xFF1A2530), rotZ = waveRoll * 0.5f)
                drawPrimitive(unitCube, 0.24f, -0.29f + vibe, -0.62f, 0.28f, 0.13f, 0.03f, Color(0xFF0A1B26))
                drawPrimitive(unitCube, 0.24f, -0.29f + vibe, -0.602f, 0.22f, 0.08f, 0.01f, Color(0xFF00E5FF), mat = MatId.EMISSIVE)
                // Boat Sculpted Steering Wheel + Hands
                drawPrimitive(unitSteeringWheel, -0.18f, -0.32f + vibe, -0.48f, 0.29f, 0.29f, 0.24f, accentCol, rotX = -18f, rotZ = helmDeg, mat = -1f)
                textures.bind(TexSlot.SKIN)
                drawPrimitive(unitHand, -0.31f, -0.32f + vibe, -0.46f, 0.074f, 0.11f, 0.068f, Color(0xFFE7BA92), rotX = -58f, mat = -1f)
                drawPrimitive(unitHand, -0.05f, -0.32f + vibe, -0.46f, 0.074f, 0.11f, 0.068f, Color(0xFFE7BA92), rotX = -58f, rotY = 180f, mat = -1f)
            } else if (activeVehicle.styleTag in TWO_WHEEL_STYLES) {
                val barTurnDeg = -steerNorm * 22f
                val leanRoll = -steerNorm * 6f
                // Visible Front Tire Fender Ahead + Fork Legs
                drawPrimitive(unitCube, 0f, -0.54f + vibe, -1.08f, 0.18f, 0.08f, 0.44f, bodyCol, rotX = -8f, rotY = barTurnDeg)
                drawPrimitive(unitCylinderLow, -0.10f, -0.44f + vibe, -0.78f, 0.04f, 0.42f, 0.04f, Color(0xFFB0BEC5), rotX = -26f, rotZ = leanRoll)
                drawPrimitive(unitCylinderLow, 0.10f, -0.44f + vibe, -0.78f, 0.04f, 0.42f, 0.04f, Color(0xFFB0BEC5), rotX = -26f, rotZ = leanRoll)
                // Fairing Cowl & Digital Bike Cluster
                drawPrimitive(unitCube, 0f, -0.45f + vibe, -0.70f, 0.36f, 0.20f, 0.24f, bodyCol, rotX = -18f, rotY = barTurnDeg, rotZ = leanRoll)
                drawPrimitive(unitCube, 0f, -0.31f + vibe, -0.62f, 0.20f, 0.09f, 0.03f, Color(0xFF111C24), rotX = -24f, rotY = barTurnDeg, rotZ = leanRoll)
                drawPrimitive(unitCube, 0f, -0.31f + vibe, -0.602f, 0.04f + 0.12f * speedRatio, 0.042f, 0.014f, accentCol, rotX = -24f, rotY = barTurnDeg, rotZ = leanRoll, mat = MatId.EMISSIVE)
                // Wide Steerable Handlebar + Side Mirrors + Gripping 5-Digit Hands
                pushRoot(0f, -0.33f + vibe, -0.56f, yawDeg = barTurnDeg, rollDeg = leanRoll)
                drawLocalMesh(unitCylinder, 0f, 0f, 0f, 0.036f, 0.74f, 0.036f, Color(0xFFB0BEC5), rz = 90f)
                drawLocalMesh(unitCylinder, -0.32f, 0f, 0f, 0.056f, 0.17f, 0.056f, Color(0xFF1A1E24), rz = 90f)
                drawLocalMesh(unitCylinder, 0.32f, 0f, 0f, 0.056f, 0.17f, 0.056f, Color(0xFF1A1E24), rz = 90f)
                drawLocalMesh(unitCylinderLow, -0.28f, 0.07f, -0.02f, 0.018f, 0.14f, 0.018f, Color(0xFFCFD8DC), rz = 16f)
                drawLocalMesh(unitCylinderLow, 0.28f, 0.07f, -0.02f, 0.018f, 0.14f, 0.018f, Color(0xFFCFD8DC), rz = -16f)
                drawLocalMesh(unitCube, -0.33f, 0.14f, -0.03f, 0.11f, 0.065f, 0.025f, Color(0xFF263238))
                drawLocalMesh(unitCube, 0.33f, 0.14f, -0.03f, 0.11f, 0.065f, 0.025f, Color(0xFF263238))
                drawLocalMesh(unitCube, -0.33f, 0.14f, -0.015f, 0.09f, 0.048f, 0.01f, Color(0xFF81D4FA))
                drawLocalMesh(unitCube, 0.33f, 0.14f, -0.015f, 0.09f, 0.048f, 0.01f, Color(0xFF81D4FA))
                textures.bind(TexSlot.SKIN)
                drawLocalMesh(unitHand, -0.31f, 0.01f, 0.02f, 0.082f, 0.12f, 0.075f, Color(0xFFE7BA92), rx = -68f, mat = -1f)
                drawLocalMesh(unitHand, 0.31f, 0.01f, 0.02f, 0.082f, 0.12f, 0.075f, Color(0xFFE7BA92), rx = -68f, ry = 180f, mat = -1f)
                pop()
            } else {
                // Full 1st-Person Interior Car / SUV / Van / Pickup / Supercar Cabin!
                val dashCol = Color(0xFF171D26)
                val pillarCol = Color(0xFF1E2632)
                val gaugeCol = accentCol
                val isSportHood = activeVehicle.styleTag == "SPORT" || activeVehicle.styleTag == "SUPERCAR"
                val hoodY = if (activeVehicle.styleTag == "TRUCK" || activeVehicle.styleTag == "SUV") -0.40f else -0.47f

                // 1) Visible Exterior Hood & Left/Right Fenders Through Clear Windshield
                drawPrimitive(unitCube, 0f, hoodY + vibe * 0.4f, -1.42f, 1.32f, 0.08f, 0.94f, bodyCol, rotX = 5f)
                drawPrimitive(unitCube, -0.68f, hoodY + 0.03f + vibe * 0.4f, -1.36f, 0.16f, 0.07f, 0.88f, bodyCol, rotX = 6f)
                drawPrimitive(unitCube, 0.68f, hoodY + 0.03f + vibe * 0.4f, -1.36f, 0.16f, 0.07f, 0.88f, bodyCol, rotX = 6f)
                if (isSportHood) {
                    drawPrimitive(unitCube, 0f, hoodY + 0.042f + vibe * 0.4f, -1.42f, 0.22f, 0.015f, 0.90f, accentCol, rotX = 5f)
                }

                // 2) Interior Windshield Frame: Slanted A-Pillars, Roof Header & Rearview Mirror
                drawPrimitive(unitCube, -0.76f, 0.06f, -0.66f, 0.075f, 1.06f, 0.085f, pillarCol, rotZ = -15f, rotX = -16f)
                drawPrimitive(unitCube, 0.76f, 0.06f, -0.66f, 0.075f, 1.06f, 0.085f, pillarCol, rotZ = 15f, rotX = -16f)
                drawPrimitive(unitCube, 0f, 0.57f, -0.58f, 1.46f, 0.08f, 0.16f, pillarCol)
                // Interior Rearview Mirror
                drawPrimitive(unitCylinderLow, 0f, 0.49f, -0.58f, 0.025f, 0.10f, 0.025f, Color(0xFF101318))
                drawPrimitive(unitCube, 0f, 0.43f, -0.56f, 0.24f, 0.065f, 0.03f, Color(0xFF14181F))
                drawPrimitive(unitCube, 0f, 0.43f, -0.543f, 0.21f, 0.050f, 0.01f, Color(0xFF90CAF9))

                // 3) Outer Painted Wing Side Mirrors
                drawPrimitive(unitCube, -0.89f, -0.17f + vibe * 0.3f, -0.74f, 0.15f, 0.09f, 0.07f, bodyCol)
                drawPrimitive(unitCube, 0.89f, -0.17f + vibe * 0.3f, -0.74f, 0.15f, 0.09f, 0.07f, bodyCol)
                drawPrimitive(unitCube, -0.88f, -0.17f + vibe * 0.3f, -0.703f, 0.12f, 0.07f, 0.01f, Color(0xFF81D4FA))
                drawPrimitive(unitCube, 0.88f, -0.17f + vibe * 0.3f, -0.703f, 0.12f, 0.07f, 0.01f, Color(0xFF81D4FA))

                // 4) Sculpted Full-Width Cabin Dashboard, Instrument Binnacle & GPS Screen
                drawPrimitive(unitCube, 0f, -0.46f + vibe * 0.5f, -0.72f, 1.68f, 0.24f, 0.40f, dashCol)
                drawPrimitive(unitCube, 0f, -0.35f + vibe * 0.5f, -0.70f, 1.66f, 0.035f, 0.34f, Color(0xFF242E3B))
                // Gauge Hood & Live Speed/RPM Emissive Bar
                drawPrimitive(unitCube, -0.24f, -0.29f + vibe * 0.5f, -0.66f, 0.32f, 0.13f, 0.10f, Color(0xFF10161E))
                drawPrimitive(unitCube, -0.24f, -0.30f + vibe * 0.5f, -0.605f, 0.26f, 0.08f, 0.02f, Color(0xFF0A141C))
                drawPrimitive(unitCube, -0.24f, -0.30f + vibe * 0.5f, -0.592f, 0.04f + 0.18f * speedRatio, 0.042f, 0.01f, gaugeCol, mat = MatId.EMISSIVE)
                // Center GPS Navigation Display & Lower Gear Shifter Console
                drawPrimitive(unitCube, 0.14f, -0.30f + vibe * 0.5f, -0.64f, 0.22f, 0.12f, 0.03f, Color(0xFF10161E))
                drawPrimitive(unitCube, 0.14f, -0.30f + vibe * 0.5f, -0.622f, 0.18f, 0.085f, 0.01f, Color(0xFF26C6DA), mat = MatId.EMISSIVE)
                drawPrimitive(unitCube, 0.14f, -0.50f + vibe * 0.5f, -0.44f, 0.24f, 0.12f, 0.26f, Color(0xFF11161D))
                drawPrimitive(unitCylinderLow, 0.14f, -0.42f + vibe * 0.5f, -0.42f, 0.024f, 0.12f, 0.024f, Color(0xFFB0BEC5), rotX = -14f)
                drawPrimitive(unitSphereLow, 0.14f, -0.36f + vibe * 0.5f, -0.405f, 0.048f, 0.048f, 0.048f, bodyCol)

                // 5) Steering Column, Sculpted 3D Torus Steering Wheel & Animated 5-Digit Driver Hands
                val wheelX = -0.24f
                val wheelY = -0.33f + vibe * 0.5f
                val wheelZ = -0.48f
                val wheelRotZ = -steerNorm * 105f
                drawPrimitive(unitCylinder, wheelX, wheelY - 0.04f, wheelZ - 0.08f, 0.07f, 0.16f, 0.07f, Color(0xFF1B222C), rotX = 72f)
                drawPrimitive(unitSteeringWheel, wheelX, wheelY, wheelZ, 0.30f, 0.30f, 0.24f, bodyCol, rotX = -18f, rotZ = wheelRotZ, mat = -1f)
                val wRad = wheelRotZ * DEG_TO_RAD
                val rGrip = 0.135f
                val lx = wheelX - cos(wRad) * rGrip
                val ly = wheelY - sin(wRad) * rGrip
                val rxH = wheelX + cos(wRad) * rGrip
                val ryH = wheelY + sin(wRad) * rGrip
                textures.bind(TexSlot.SKIN)
                drawPrimitive(unitHand, lx, ly, wheelZ + 0.025f, 0.078f, 0.118f, 0.072f, Color(0xFFE7BA92), rotX = -60f, mat = -1f)
                drawPrimitive(unitHand, rxH, ryH, wheelZ + 0.025f, 0.078f, 0.118f, 0.072f, Color(0xFFE7BA92), rotX = -60f, rotY = 180f, mat = -1f)
            }
            return
        }

        val bobY = state.walkBobY * 0.45f
        val swayX = state.walkSwayX * 0.65f
        val swing = sin(state.toolSwingProgress * Math.PI).toFloat()
        val hx = 0.34f + swayX - swing * 0.08f
        val hy = -0.32f + bobY + swing * 0.06f
        val hz = -0.62f - swing * 0.16f

        textures.bind(TexSlot.SKIN)
        drawPrimitive(unitCapsule, hx + 0.09f, hy - 0.10f, hz + 0.18f, 0.095f, 0.34f, 0.095f, Color(0xFFE7BA92), rotX = -62f + swing * 22f, rotY = -18f, mat = MatId.SKIN_ORGANIC)
        drawPrimitive(unitHand, hx, hy, hz, 0.11f, 0.16f, 0.09f, Color(0xFFE7BA92), rotX = -64f + swing * 24f, rotY = 180f, mat = -1f)
        textures.bind(TexSlot.WHITE)

        when (state.activeTool) {
            ActiveTool.FEED_BIRD, ActiveTool.FEED_FISH -> {
                val pouchCol = if (state.activeTool == ActiveTool.FEED_BIRD) Color(0xFFE8A838) else Color(0xFFDE5D3B)
                drawPrimitive(unitCube, hx - 0.02f, hy + 0.07f, hz - 0.04f, 0.12f, 0.16f, 0.07f, pouchCol, rotZ = 14f - swing * 28f)
            }
            ActiveTool.WATER_BIRD, ActiveTool.SIPHON_TANK -> {
                drawPrimitive(unitCylinder, hx - 0.02f, hy + 0.08f, hz - 0.04f, 0.09f, 0.18f, 0.09f, Color(0xFF28B5C4), rotZ = 12f - swing * 24f)
            }
            ActiveTool.CLEAN_CAGE, ActiveTool.ALGAE_SCRAPE -> {
                drawPrimitive(unitCylinder, hx - 0.02f, hy + 0.10f, hz - 0.05f, 0.03f, 0.22f, 0.03f, Color(0xFFCFD8DC), rotX = -35f + swing * 30f)
                drawPrimitive(unitCube, hx - 0.02f, hy + 0.18f, hz - 0.12f, 0.13f, 0.06f, 0.07f, Color(0xFFFFD54F), rotX = -35f + swing * 30f)
            }
            ActiveTool.NET_CATCH -> {
                drawPrimitive(unitCylinder, hx - 0.02f, hy + 0.10f, hz - 0.08f, 0.025f, 0.28f, 0.025f, Color(0xFFB0BEC5), rotX = -52f + swing * 32f)
                drawPrimitive(unitCylinder, hx - 0.02f, hy + 0.20f, hz - 0.22f, 0.16f, 0.02f, 0.16f, Color(0xFF47C5CA), rotX = -15f + swing * 32f)
            }
            ActiveTool.TREAT_VET -> {
                drawPrimitive(unitCylinder, hx - 0.01f, hy + 0.07f, hz - 0.04f, 0.065f, 0.15f, 0.065f, Color(0xFF2E8B57), rotZ = 10f - swing * 25f)
            }
            ActiveTool.BUILD_MODE -> {
                drawPrimitive(unitCube, hx - 0.06f, hy + 0.06f, hz - 0.06f, 0.20f, 0.13f, 0.025f, Color(0xFF1F2D2B), rotX = -30f, rotY = -14f)
                drawPrimitive(unitCube, hx - 0.06f, hy + 0.06f, hz - 0.07f, 0.17f, 0.10f, 0.01f, Color(0xFF47C5CA), rotX = -30f, rotY = -14f, mat = MatId.EMISSIVE)
            }
            else -> Unit
        }
    }

    private fun isVisible(
        wx: Float,
        wz: Float,
        radius: Float,
        camX: Float,
        camZ: Float,
        lookX: Float,
        lookZ: Float,
        maxDist: Float
    ): Boolean {
        val dx = wx - camX
        val dz = wz - camZ
        val distSq = dx * dx + dz * dz
        if (distSq > maxDist * maxDist) return false
        if (distSq <= (radius + 2.5f) * (radius + 2.5f)) return true
        // Tightened horizontal frustum cone check (rejects side-peripheral offscreen meshes beyond 5m)
        val dot = dx * lookX + dz * lookZ
        val adj = dot + radius
        if (adj <= 0f) return false
        if (distSq > 25f && adj * adj < 0.18f * distSq) return false
        return true
    }

    private fun isWithinDistSq(wx: Float, wz: Float, camX: Float, camZ: Float, maxDistSq: Float): Boolean {
        val dx = wx - camX
        val dz = wz - camZ
        return dx * dx + dz * dz < maxDistSq
    }

    private fun lerpAngleDeg(from: Float, to: Float, alpha: Float): Float {
        var diff = (to - from) % 360f
        if (diff > 180f) diff -= 360f
        if (diff < -180f) diff += 360f
        return from + diff * alpha
    }

    private fun drawPrimitive(
        mesh: PrimitiveMesh,
        cx: Float,
        cy: Float,
        cz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        color: Color,
        rotX: Float = 0f,
        rotY: Float = 0f,
        rotZ: Float = 0f,
        alpha: Float = 1f,
        mat: Float = MatId.STANDARD
    ) {
        val mm = modelMatrix
        if (rotX == 0f && rotY == 0f && rotZ == 0f) {
            mm[0] = sx; mm[1] = 0f; mm[2] = 0f; mm[3] = 0f
            mm[4] = 0f; mm[5] = sy; mm[6] = 0f; mm[7] = 0f
            mm[8] = 0f; mm[9] = 0f; mm[10] = sz; mm[11] = 0f
            mm[12] = cx; mm[13] = cy; mm[14] = cz; mm[15] = 1f
        } else if (rotX == 0f && rotZ == 0f) {
            val rad = rotY * DEG_TO_RAD
            val c = cos(rad)
            val s = sin(rad)
            mm[0] = c * sx; mm[1] = 0f; mm[2] = -s * sx; mm[3] = 0f
            mm[4] = 0f; mm[5] = sy; mm[6] = 0f; mm[7] = 0f
            mm[8] = s * sz; mm[9] = 0f; mm[10] = c * sz; mm[11] = 0f
            mm[12] = cx; mm[13] = cy; mm[14] = cz; mm[15] = 1f
        } else {
            Matrix.setIdentityM(mm, 0)
            Matrix.translateM(mm, 0, cx, cy, cz)
            if (rotY != 0f) Matrix.rotateM(mm, 0, rotY, 0f, 1f, 0f)
            if (rotX != 0f) Matrix.rotateM(mm, 0, rotX, 1f, 0f, 0f)
            if (rotZ != 0f) Matrix.rotateM(mm, 0, rotZ, 0f, 0f, 1f)
            Matrix.scaleM(mm, 0, sx, sy, sz)
        }
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        if (uMvpLoc >= 0) GLES20.glUniformMatrix4fv(uMvpLoc, 1, false, mvpMatrix, 0)
        if (uModelLoc >= 0) GLES20.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        setTintAndMat(color.red, color.green, color.blue, alpha, mat)
        drawMesh(mesh)
    }

    private fun setTintAndMat(r: Float, g: Float, b: Float, a: Float, mat: Float) {
        if (uColorTintLoc >= 0 && (r != cachedTintR || g != cachedTintG || b != cachedTintB || a != cachedTintA)) {
            GLES20.glUniform4f(uColorTintLoc, r, g, b, a)
            cachedTintR = r
            cachedTintG = g
            cachedTintB = b
            cachedTintA = a
        }
        if (uMatOverrideLoc >= 0 && mat != cachedMatOverride) {
            GLES20.glUniform1f(uMatOverrideLoc, mat)
            cachedMatOverride = mat
        }
    }

    private fun uploadPrimitiveVbos() {
        ensureMeshVbo(unitCube)
        ensureMeshVbo(unitSphere)
        ensureMeshVbo(unitSphereLow)
        ensureMeshVbo(unitCylinder)
        ensureMeshVbo(unitCylinderLow)
        ensureMeshVbo(unitCone)
        ensureMeshVbo(unitWedge)
        ensureMeshVbo(unitCapsule)
        ensureMeshVbo(unitTorso)
        ensureMeshVbo(unitFishBody)
        ensureMeshVbo(unitDiscusBody)
        ensureMeshVbo(unitSharkMesh)
        ensureMeshVbo(unitMantaMesh)
        ensureMeshVbo(unitSeahorseMesh)
        ensureMeshVbo(unitSnailShell)
        ensureMeshVbo(unitShrimpBody)
        ensureMeshVbo(unitSweptFin)
        ensureMeshVbo(unitBirdBody)
        ensureMeshVbo(unitBirdHead)
        ensureMeshVbo(unitBirdTalons)
        ensureMeshVbo(unitBirdWing)
        ensureMeshVbo(unitTailFin)
        ensureMeshVbo(unitFlowingFin)
        ensureMeshVbo(unitHookBeak)
        ensureMeshVbo(unitToucanBill)
        ensureMeshVbo(unitDragonBody)
        ensureMeshVbo(unitCrystalJelly)
        ensureMeshVbo(unitLeafCluster)
        ensureMeshVbo(unitHumanHead)
        ensureMeshVbo(unitHairCap)
        ensureMeshVbo(unitLimb)
        ensureMeshVbo(unitHand)
        ensureMeshVbo(unitShoe)
        ensureMeshVbo(unitCarChassis)
        ensureMeshVbo(unitSportChassis)
        ensureMeshVbo(unitSuvChassis)
        ensureMeshVbo(unitPickupBody)
        ensureMeshVbo(unitVanBody)
        ensureMeshVbo(unitTruckCab)
        ensureMeshVbo(unitCarCabin)
        ensureMeshVbo(unitTreadedTire)
        ensureMeshVbo(unitAlloyRim)
        ensureMeshVbo(unitMotoFrame)
        ensureMeshVbo(unitBoatHull)
        ensureMeshVbo(unitCurvedSail)
        ensureMeshVbo(unitSupersonicJet)
        ensureMeshVbo(unitJetCanopy)
        ensureMeshVbo(unitPropPlaneAirframe)
        ensureMeshVbo(unitTwistedProp)
        ensureMeshVbo(unitHeliFuselage)
        ensureMeshVbo(unitSteeringWheel)
        ensureMeshVbo(unitPlaneFuselage)
        ensureMeshVbo(unitAeroWing)
        ensureMeshVbo(unitCageWiresRegular)
        ensureMeshVbo(unitCageWiresAviary)
        ensureMeshVbo(unitRainCluster)
        ensureMeshVbo(unitSnowCluster)
        ensureMeshVbo(skyDome)
    }

    private fun ensureMeshVbo(mesh: PrimitiveMesh): Int {
        if (mesh.vboId != 0) return mesh.vboId
        if (mesh.vertexCount <= 0) return 0
        GLES20.glGenBuffers(1, vboScratch, 0)
        val id = vboScratch[0]
        if (id != 0) {
            mesh.buffer.position(0)
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, id)
            GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, mesh.vertexCount * 48, mesh.buffer, GLES20.GL_STATIC_DRAW)
            boundVboId = id
            mesh.vboId = id
            activeVboIds.add(id)
        }
        return id
    }

    private fun deleteChunkVbos(chunks: List<StaticWorldChunk>) {
        if (boundVboId > 0) {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
            boundVboId = -1
        }
        for (chunk in chunks) {
            for (m in chunk.batches.values) {
                val id = m.vboId
                if (id != 0) {
                    vboScratch[0] = id
                    GLES20.glDeleteBuffers(1, vboScratch, 0)
                    m.vboId = 0
                    activeVboIds.remove(id)
                }
            }
        }
    }

    private fun drawMesh(mesh: PrimitiveMesh) {
        if (mesh.vertexCount <= 0) return
        val vboId = ensureMeshVbo(mesh)
        if (vboId == 0) {
            if (boundVboId != 0) {
                GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
                boundVboId = 0
            }
            drawBuffer(mesh.buffer, mesh.vertexCount)
            return
        }
        if (!attribsEnabled) {
            if (aPosLoc >= 0) GLES20.glEnableVertexAttribArray(aPosLoc)
            if (aNormLoc >= 0) GLES20.glEnableVertexAttribArray(aNormLoc)
            if (aTexLoc >= 0) GLES20.glEnableVertexAttribArray(aTexLoc)
            if (aColorLoc >= 0) GLES20.glEnableVertexAttribArray(aColorLoc)
            if (aMatLoc >= 0) GLES20.glEnableVertexAttribArray(aMatLoc)
            attribsEnabled = true
        }
        if (boundVboId != vboId) {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)
            boundVboId = vboId
            val stride = 48
            if (aPosLoc >= 0) GLES20.glVertexAttribPointer(aPosLoc, 3, GLES20.GL_FLOAT, false, stride, 0)
            if (aNormLoc >= 0) GLES20.glVertexAttribPointer(aNormLoc, 3, GLES20.GL_FLOAT, false, stride, 12)
            if (aTexLoc >= 0) GLES20.glVertexAttribPointer(aTexLoc, 2, GLES20.GL_FLOAT, false, stride, 24)
            if (aColorLoc >= 0) GLES20.glVertexAttribPointer(aColorLoc, 3, GLES20.GL_FLOAT, false, stride, 32)
            if (aMatLoc >= 0) GLES20.glVertexAttribPointer(aMatLoc, 1, GLES20.GL_FLOAT, false, stride, 44)
        }
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    }

    private fun drawBuffer(buf: FloatBuffer, vertexCount: Int) {
        val stride = 12 * 4
        if (aPosLoc >= 0) {
            buf.position(0)
            GLES20.glEnableVertexAttribArray(aPosLoc)
            GLES20.glVertexAttribPointer(aPosLoc, 3, GLES20.GL_FLOAT, false, stride, buf)
        }
        if (aNormLoc >= 0) {
            buf.position(3)
            GLES20.glEnableVertexAttribArray(aNormLoc)
            GLES20.glVertexAttribPointer(aNormLoc, 3, GLES20.GL_FLOAT, false, stride, buf)
        }
        if (aTexLoc >= 0) {
            buf.position(6)
            GLES20.glEnableVertexAttribArray(aTexLoc)
            GLES20.glVertexAttribPointer(aTexLoc, 2, GLES20.GL_FLOAT, false, stride, buf)
        }
        if (aColorLoc >= 0) {
            buf.position(8)
            GLES20.glEnableVertexAttribArray(aColorLoc)
            GLES20.glVertexAttribPointer(aColorLoc, 3, GLES20.GL_FLOAT, false, stride, buf)
        }
        if (aMatLoc >= 0) {
            buf.position(11)
            GLES20.glEnableVertexAttribArray(aMatLoc)
            GLES20.glVertexAttribPointer(aMatLoc, 1, GLES20.GL_FLOAT, false, stride, buf)
        }

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
    }

    private fun linkProgram(vsSource: String, fsSource: String): Int {
        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vsSource)
        if (vs == 0) return 0
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fsSource)
        if (fs == 0) {
            GLES20.glDeleteShader(vs)
            return 0
        }
        val prog = GLES20.glCreateProgram()
        GLES20.glAttachShader(prog, vs)
        GLES20.glAttachShader(prog, fs)
        GLES20.glLinkProgram(prog)
        val linkStatus = IntArray(1)
        GLES20.glGetProgramiv(prog, GLES20.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] == 0) {
            Log.e(TAG, "Program link error: ${GLES20.glGetProgramInfoLog(prog)}")
            GLES20.glDeleteProgram(prog)
            return 0
        }
        return prog
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        val compiled = IntArray(1)
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
        if (compiled[0] == 0) {
            Log.e(TAG, "Shader compile error: ${GLES20.glGetShaderInfoLog(shader)}")
            GLES20.glDeleteShader(shader)
            return 0
        }
        return shader
    }

    companion object {
        private const val TAG = "World3DRenderer"
        private const val DEG_TO_RAD = (Math.PI / 180.0).toFloat()
        private val TWO_WHEEL_STYLES = setOf("BIKE", "SCOOTER", "MOTO", "ATV")
        private val SIGN_PAIR = floatArrayOf(-1f, 1f)
        private val TREASURE_CHEST_X = floatArrayOf(78f, 89f, 99f, 75f)
        private val TREASURE_CHEST_Z = floatArrayOf(188f, 200f, 195f, 203f)
        private val CRUISER_WHEEL_X = floatArrayOf(-0.92f, 0.92f, -0.92f, 0.92f)
        private val CRUISER_WHEEL_Z = floatArrayOf(1.25f, 1.25f, -1.25f, -1.25f)
        private val VAN_WHEEL_X = floatArrayOf(-0.88f, 0.88f, -0.88f, 0.88f)
        private val VAN_WHEEL_Z = floatArrayOf(1.15f, 1.15f, -1.15f, -1.15f)
        private val VIP_SHIRTS = listOf(Color(0xFF6C3EC7), Color(0xFF1C6E7D), Color(0xFF8E244D))
        private val CUST_SHIRTS = listOf(Color(0xFFD97736), Color(0xFF2E7D6B), Color(0xFF3E6B9C), Color(0xFFC0564B))
        private val PANTS_PALETTE = listOf(Color(0xFF263238), Color(0xFF2B3A42), Color(0xFF3A302B))
        private val HAIR_PALETTE = listOf(Color(0xFF231D1A), Color(0xFF5D4037), Color(0xFF8C6239), Color(0xFFB5B2AC))
        private val COL_SIGN_OPEN = Color(0xFF2E8B57)
        private val COL_SIGN_CLOSED = Color(0xFFC94A38)
        private val COL_SIGN_FRAME = Color(0xFF8C6D53)
        private val COL_ALARM_RED = Color(0xFFFF1744)
        private val COL_ALARM_DARK = Color(0xFF420A0A)
        private val COL_ALARM_OK = Color(0xFF26D07C)
        private val COL_DARK_SLATE = Color(0xFF263238)
        private val COL_CRATE_WOOD = Color(0xFFC59663)
        private val COL_CRATE_LID = Color(0xFFD6AA78)
        private val COL_CREAM_LABEL = Color(0xFFFDFBF7)
        private val COL_CRATE_STRAP = Color(0xFF4E3B2C)
        private val COL_AMBER_GLOW = Color(0xFFFFD54F)
        private val COL_CRATE_ANIMAL = Color(0xFFD1A06A)
        private val COL_CRATE_SUPPLY = Color(0xFFB58656)
        private val COL_CRATE_ANIMAL_LID = Color(0xFFE0B482)
        private val COL_CRATE_RIBBON = Color(0xFFD89B48)
        private val COL_CRATE_CODE = Color(0xFFFF7043)
        private val COL_WARM_BEAM = Color(0xFFFFF3B0)
        private val COL_PED1_SHIRT = Color(0xFF2B7A78)
        private val COL_PED1_PANTS = Color(0xFF2B3A42)
        private val COL_PED1_HAIR = Color(0xFF3E2723)
        private val COL_PED2_SHIRT = Color(0xFFD96B43)
        private val COL_PED2_PANTS = Color(0xFF354052)
        private val COL_PED2_HAIR = Color(0xFF6B4226)
        private val COL_PED3_SHIRT = Color(0xFF457B9D)
        private val COL_PED3_PANTS = Color(0xFF1D3557)
        private val COL_PED3_HAIR = Color(0xFF222222)
        private val COL_CROWD_SKIN = Color(0xFFF3C8A0)

        private data class CrowdRoute(
            val x1: Float, val z1: Float, val x2: Float, val z2: Float,
            val yawFwd: Float, val yawBack: Float, val speed: Float, val phase: Float,
            val shirt: Color, val pants: Color, val hair: Color, val hasBag: Boolean = false
        ) {
            val routeLen: Float = sqrt((x2 - x1) * (x2 - x1) + (z2 - z1) * (z2 - z1)).coerceAtLeast(1f)
        }

        private data class TrafficRoute(
            val vehicle: VehicleType,
            val x1: Float, val z1: Float, val x2: Float, val z2: Float,
            val yawDeg: Float, val speed: Float, val phase: Float
        ) {
            val routeLen: Float = sqrt((x2 - x1) * (x2 - x1) + (z2 - z1) * (z2 - z1)).coerceAtLeast(1f)
        }

        private data class ParkedCarSpec(
            val vehicle: VehicleType,
            val x: Float, val z: Float, val yawDeg: Float
        )

        private val CITY_CROWD_ROUTES: List<CrowdRoute> = listOf(
            // Core Town, Bakery, Police & Dealership Sidewalks
            CrowdRoute(-78f, 3.2f, -34f, 3.2f, 90f, -90f, 1.10f, 0.4f, Color(0xFFE07A5F), Color(0xFF263238), Color(0xFF2B201A), true),
            CrowdRoute(-62f, 4.4f, -18f, 4.4f, 90f, -90f, 0.96f, 2.7f, Color(0xFF3D5A80), Color(0xFF2B3A42), Color(0xFF5D4037)),
            CrowdRoute(20f, 3.4f, 88f, 3.4f, 90f, -90f, 1.15f, 1.1f, Color(0xFF2E7D6B), Color(0xFF37474F), Color(0xFF1C1816), true),
            CrowdRoute(48f, 11.4f, 96f, 11.4f, 90f, -90f, 0.88f, 4.2f, Color(0xFFF4A261), Color(0xFF1D3557), Color(0xFF4A3121)),
            CrowdRoute(-180f, 3.4f, -110f, 3.4f, 90f, -90f, 1.05f, 3.3f, Color(0xFF5C6BC0), Color(0xFF263238), Color(0xFF3E2723), true),
            CrowdRoute(-160f, 11.6f, -92f, 11.6f, 90f, -90f, 0.92f, 0.8f, Color(0xFF26A69A), Color(0xFF354052), Color(0xFF8C6239)),
            // Ring Road & Market Plaza
            CrowdRoute(-68f, -21.5f, 4f, -21.5f, 90f, -90f, 1.02f, 5.1f, Color(0xFFD81B60), Color(0xFF263238), Color(0xFF222222), true),
            CrowdRoute(12f, -22.8f, 94f, -22.8f, 90f, -90f, 1.08f, 1.9f, Color(0xFF00897B), Color(0xFF2B3A42), Color(0xFF5D4037)),
            // Central Park & Market Street
            CrowdRoute(-24f, -44f, 36f, -44f, 90f, -90f, 0.85f, 2.1f, Color(0xFFFB8C00), Color(0xFF2E3A46), Color(0xFF3B2A20)),
            CrowdRoute(-24f, -70f, 42f, -70f, 90f, -90f, 0.90f, 4.6f, Color(0xFF7CB342), Color(0xFF263238), Color(0xFF6B4226), true),
            CrowdRoute(-82f, -39.2f, -40f, -39.2f, 90f, -90f, 1.04f, 0.3f, Color(0xFF8E24AA), Color(0xFF1D3557), Color(0xFF231D1A)),
            // Downtown Financial Skyscraper Avenues (busy crowds!)
            CrowdRoute(116f, 3.5f, 182f, 3.5f, 90f, -90f, 1.18f, 1.4f, Color(0xFF1E88E5), Color(0xFF212121), Color(0xFF2B201A), true),
            CrowdRoute(116f, 4.5f, 254f, 4.5f, 90f, -90f, 1.06f, 6.2f, Color(0xFFC62828), Color(0xFF263238), Color(0xFF4E342E)),
            CrowdRoute(194f, 3.6f, 296f, 3.6f, 90f, -90f, 1.12f, 2.9f, Color(0xFF00838F), Color(0xFF2B3A42), Color(0xFF222222), true),
            CrowdRoute(116f, -39.5f, 182f, -39.5f, 90f, -90f, 1.15f, 3.7f, Color(0xFF455A64), Color(0xFF1C2026), Color(0xFF5D4037)),
            CrowdRoute(194f, -39.5f, 256f, -39.5f, 90f, -90f, 1.08f, 0.9f, Color(0xFFE65100), Color(0xFF263238), Color(0xFF3E2723), true),
            CrowdRoute(116.2f, -176f, 116.2f, -12f, 0f, 180f, 1.14f, 2.5f, Color(0xFF3949AB), Color(0xFF212121), Color(0xFF231D1A)),
            CrowdRoute(182.8f, -176f, 182.8f, -12f, 0f, 180f, 1.10f, 5.4f, Color(0xFF00897B), Color(0xFF263238), Color(0xFF6B4226), true),
            CrowdRoute(192.6f, -176f, 192.6f, -12f, 0f, 180f, 1.04f, 1.2f, Color(0xFFAD1457), Color(0xFF2E3A46), Color(0xFF2B201A)),
            // North Suburbs, University & Hospital Quarter
            CrowdRoute(-82f, -87.4f, 44f, -87.4f, 90f, -90f, 1.00f, 3.8f, Color(0xFF2E7D6B), Color(0xFF263238), Color(0xFF4A3121), true),
            CrowdRoute(-184f, -87.4f, -100f, -87.4f, 90f, -90f, 0.96f, 1.7f, Color(0xFFD97736), Color(0xFF37474F), Color(0xFF222222)),
            CrowdRoute(-82f, -137.4f, 46f, -137.4f, 90f, -90f, 1.08f, 4.9f, Color(0xFF1565C0), Color(0xFF1D3557), Color(0xFF5D4037), true),
            CrowdRoute(-36.8f, -184f, -36.8f, -42f, 0f, 180f, 1.02f, 0.6f, Color(0xFFF57C00), Color(0xFF263238), Color(0xFF2B201A)),
            CrowdRoute(56.8f, -184f, 56.8f, -42f, 0f, 180f, 1.06f, 3.1f, Color(0xFF5E35B1), Color(0xFF2B3A42), Color(0xFF6B4226), true),
            // Logistics Hub & Airport Terminal Sidewalks
            CrowdRoute(58f, -39.5f, 104f, -39.5f, 90f, -90f, 0.98f, 2.2f, Color(0xFFEF6C00), Color(0xFF263238), Color(0xFF222222)),
            CrowdRoute(-186f, -77.5f, -102f, -77.5f, 90f, -90f, 1.05f, 4.4f, Color(0xFF0097A7), Color(0xFF1D3557), Color(0xFF3E2723), true)
        )

        private val PARKED_CITY_CARS: List<ParkedCarSpec> = listOf(
            ParkedCarSpec(VehicleType.HATCHBACK_CITY, -58f, 4.3f, 90f),
            ParkedCarSpec(VehicleType.FAMILY_SEDAN, -22f, 4.3f, -90f),
            ParkedCarSpec(VehicleType.CLASSIC_TAXI, 126f, 4.2f, 90f),
            ParkedCarSpec(VehicleType.LUXURY_SUV, 148f, 4.2f, 90f),
            ParkedCarSpec(VehicleType.SPORTS_GT, 206f, 4.2f, -90f),
            ParkedCarSpec(VehicleType.PANEL_VAN, 66f, -39.5f, 90f),
            ParkedCarSpec(VehicleType.PICKUP_TRUCK, 94f, -39.5f, -90f),
            ParkedCarSpec(VehicleType.MICRO_EV, -15f, -87.4f, 90f),
            ParkedCarSpec(VehicleType.OFFROAD_JEEP, 34f, -87.4f, -90f),
            ParkedCarSpec(VehicleType.FAMILY_SEDAN, -62f, -137.4f, 90f)
        )

        private data class SeaShipRoute(
            val vehicle: VehicleType,
            val x1: Float,
            val z1: Float,
            val x2: Float,
            val z2: Float,
            val yawDeg: Float,
            val speed: Float,
            val phase: Float
        )

        private val SEA_SHIP_ROUTES: List<SeaShipRoute> = listOf(
            SeaShipRoute(VehicleType.LUXURY_YACHT, -160f, 52f, 260f, 52f, 90f, 6.4f, 18f),
            SeaShipRoute(VehicleType.SEA_CARGO_SHIP, 280f, 76f, -180f, 76f, -90f, 5.2f, 95f),
            SeaShipRoute(VehicleType.SAIL_YACHT, -120f, 62f, 210f, 62f, 90f, 4.6f, 150f),
            SeaShipRoute(VehicleType.SPEEDBOAT, 240f, 42f, -140f, 42f, -90f, 9.5f, 60f)
        )
    }
}
