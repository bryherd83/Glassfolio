# Glassfolio's startup film: three brushed-gold bars rise out of a glossy floor, a light sweeps across
# them and the camera eases in. The app fades the name in over the last frames (BootScreen).
# Run: blender -b -P art/intro.py -- OUT_DIR dark|light [FRAME]   (FRAME renders one still)
# Then: ffmpeg -i OUT_DIR/dark_%04d.png -q:v 3 src/intro/frame%02d.jpg   (the app plays these 96 frames itself)
import bpy, math, sys

args = sys.argv[sys.argv.index("--") + 1:]
out_dir = args[0].rstrip("/\\")
theme = args[1]
still = int(args[2]) if len(args) > 2 else None

DARK = theme == "dark"
FPS = 24
FRAMES = 96  # 4 seconds

bpy.ops.wm.read_factory_settings(use_empty=True)
scene = bpy.context.scene

def lin(hexstr):
    h = hexstr.lstrip("#")
    def ch(c):
        c = int(c, 16) / 255
        return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4
    return (ch(h[0:2]), ch(h[2:4]), ch(h[4:6]), 1)

BG = "#09090b" if DARK else "#f6f4ef"

def principled(name, color, metallic, rough, coat=0.0):
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    p = m.node_tree.nodes["Principled BSDF"]
    p.inputs["Base Color"].default_value = color
    p.inputs["Metallic"].default_value = metallic
    p.inputs["Roughness"].default_value = rough
    p.inputs["Coat Weight"].default_value = coat
    p.inputs["Coat Roughness"].default_value = 0.05
    return m, p

# --- floor: a glossy plane that mirrors the bars, fading into the background far away
bpy.ops.mesh.primitive_plane_add(size=60, location=(0, 0, 0))
floor = bpy.context.active_object
floor_color = lin("#050506") if DARK else lin("#efebe2")
fm, fp = principled("floor", floor_color, 0.0, 0.18 if DARK else 0.28, coat=0.6)
floor.data.materials.append(fm)

# --- bars: brushed gold, rounded edges; they grow from the floor
gold = (1.0, 0.72, 0.36, 1) if DARK else (0.80, 0.56, 0.24, 1)
bar_mat, bar_p = principled("gold", gold, 1.0, 0.16, coat=0.4)
bar_p.inputs["Anisotropic"].default_value = 0.5  # a brushed-metal stretch to the highlights
heights = [38 / 92 * 2.2, 62 / 92 * 2.2, 2.2]
width, gap = 0.5, 0.2
bars = []
for i, h in enumerate(heights):
    x = (i - 1) * (width + gap)
    bpy.ops.mesh.primitive_cube_add(size=1, location=(x, 0, 0))
    bar = bpy.context.active_object
    bpy.ops.transform.translate(value=(0, 0, 0.5))  # origin at the bottom so it grows upward
    bpy.context.scene.cursor.location = (x, 0, 0)
    bpy.ops.object.origin_set(type="ORIGIN_CURSOR")
    bar.scale = (width, width, h)
    bpy.ops.object.transform_apply(scale=True)
    bev = bar.modifiers.new("round", "BEVEL")
    bev.width = 0.05
    bev.segments = 8
    bpy.ops.object.shade_smooth()
    bar.data.materials.append(bar_mat)
    bars.append(bar)

def ease_out_back(t, s=1.4):
    t -= 1
    return t * t * ((s + 1) * t + s) + 1

# each bar rises over 22 frames, 5 frames after the one before
for i, bar in enumerate(bars):
    start = 6 + i * 5
    for f in range(1, FRAMES + 1):
        t = min(max((f - start) / 22, 0), 1)
        z = max(ease_out_back(t), 0.0005) if t > 0 else 0.0005
        bar.scale = (1, 1, z)
        bar.keyframe_insert("scale", frame=f)

# --- lights
def area(name, loc, color, power, size_x, size_y, aim=(0, 0, 1.0)):
    data = bpy.data.lights.new(name, "AREA")
    data.shape = "RECTANGLE"
    data.size, data.size_y = size_x, size_y
    data.color = color
    data.energy = power
    obj = bpy.data.objects.new(name, data)
    obj.location = loc
    target = bpy.data.objects.new(name + "_aim", None)
    target.location = aim
    scene.collection.objects.link(target)
    c = obj.constraints.new("TRACK_TO")
    c.target = target
    scene.collection.objects.link(obj)
    return obj

warm = (1.0, 0.93, 0.82)
key = area("key", (-3, -4, 5), warm, 260 if DARK else 500, 4, 2)
area("rim_left", (-3.5, 3, 2.5), warm, 500, 0.4, 5)
area("rim_right", (3.5, 3, 2.5), warm, 500, 0.4, 5)
sweep = area("sweep", (-6, -3, 1.6), (1, 0.97, 0.9), 1600, 0.25, 6)
# every light lights only the bars, so the floor shows nothing but their reflections
lit = bpy.data.collections.new("bars")
for bar in bars:
    lit.objects.link(bar)
for light in [o for o in scene.objects if o.type == "LIGHT"]:
    light.light_linking.receiver_collection = lit

# studio panels outside the frame: the gold mirrors them as long soft gradients
def panel(name, loc, rot, size, strength):
    bpy.ops.mesh.primitive_plane_add(size=1, location=loc, rotation=rot)
    p = bpy.context.active_object
    p.name = name
    p.scale = size
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    nodes = m.node_tree.nodes
    nodes.clear()
    e = nodes.new("ShaderNodeEmission")
    e.inputs["Color"].default_value = (1.0, 0.95, 0.88, 1)
    e.inputs["Strength"].default_value = strength
    o = nodes.new("ShaderNodeOutputMaterial")
    m.node_tree.links.new(e.outputs[0], o.inputs["Surface"])
    p.data.materials.append(m)
    p.visible_camera = False
    p.light_linking.receiver_collection = lit  # only the bars mirror it; the floor stays dark
    return p

panel("panel_left", (-4.5, -1.5, 2.2), (0, math.radians(-90), math.radians(20)), (3.2, 1.2, 1), 6)
panel("panel_right", (4.5, -1.5, 2.2), (0, math.radians(90), math.radians(-20)), (3.2, 1.2, 1), 4)
panel("panel_top", (0, -1.2, 5.5), (math.radians(10), 0, 0), (4, 0.6, 1), 5)
panel("panel_front", (0, -9, 2.6), (math.radians(80), 0, 0), (5, 1.6, 1), 1.6)
for f, x in ((1, -6), (30, -6), (72, 6), (FRAMES, 6)):
    sweep.location.x = x
    sweep.keyframe_insert("location", frame=f)

world = bpy.data.worlds.new("sky")
world.use_nodes = True
bg = world.node_tree.nodes["Background"]
bg.inputs["Color"].default_value = lin(BG)
bg.inputs["Strength"].default_value = 1.0 if not DARK else 0.4
scene.world = world

# --- camera: low, eases in and swings a little toward the front
cam_data = bpy.data.cameras.new("cam")
cam_data.lens = 55
cam_data.dof.use_dof = True
cam_data.dof.aperture_fstop = 2.2
cam = bpy.data.objects.new("cam", cam_data)
scene.collection.objects.link(cam)
scene.camera = cam
focus = bpy.data.objects.new("focus", None)
focus.location = (0, 0, 1.0)
scene.collection.objects.link(focus)
cam_data.dof.focus_object = focus
track = cam.constraints.new("TRACK_TO")
track.target = focus

def smooth(t):
    return t * t * (3 - 2 * t)

for f in range(1, FRAMES + 1):
    t = smooth((f - 1) / (FRAMES - 1))
    angle = math.radians(-24 + 18 * t)
    dist = 11.5 - 2.0 * t
    cam.location = (dist * math.sin(angle), -dist * math.cos(angle), 1.0 + 0.3 * t)
    cam.keyframe_insert("location", frame=f)

# --- render
scene.frame_start, scene.frame_end = 1, FRAMES
scene.render.fps = FPS
scene.render.engine = "CYCLES"
scene.cycles.samples = 64
scene.cycles.use_denoising = True
scene.render.resolution_x, scene.render.resolution_y = 1920, 1080
scene.render.image_settings.file_format = "PNG"
scene.render.image_settings.color_mode = "RGB"
# light: Standard keeps the backdrop exactly the app's ivory; dark: AgX for the film's rich highlights
scene.view_settings.view_transform = "AgX" if DARK else "Standard"
if DARK:
    scene.view_settings.look = "AgX - Medium High Contrast"
prefs = bpy.context.preferences.addons["cycles"].preferences
for kind in ("OPTIX", "CUDA", "HIP", "ONEAPI"):
    try:
        prefs.compute_device_type = kind
        prefs.get_devices()
        if any(d.type == kind for d in prefs.devices):
            for d in prefs.devices:
                d.use = d.type == kind
            scene.cycles.device = "GPU"
            print("render device:", kind)
            break
    except TypeError:
        continue

if still is not None:
    scene.frame_set(still)
    scene.render.filepath = f"{out_dir}/still_{theme}_{still}.png"
    bpy.ops.render.render(write_still=True)
else:
    scene.render.filepath = f"{out_dir}/{theme}_"
    bpy.ops.render.render(animation=True)
