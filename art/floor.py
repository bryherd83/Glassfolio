# The glossy floor strip under the results screen's top pick: a thin gold light lying on the same floor
# as the startup film, seen from low, so its reflection stretches toward the camera. Rendered on pure black
# (dark) or pure white (light) so the floor's own color drops out; ffmpeg then turns that into transparency
# and fades both ends over 360 px (the light runs from x 205 to 1393 in the render).
# Run: blender -b -P art/floor.py -- floor_dark.png dark   (and the same with light)
# Then: ffmpeg -i floor_dark.png -vf "format=rgba,geq=r='255*r(X\,Y)/max(1\,max(r(X\,Y)\,max(g(X\,Y)\,b(X\,Y))))':g='255*g(X\,Y)/max(1\,max(r(X\,Y)\,max(g(X\,Y)\,b(X\,Y))))':b='255*b(X\,Y)/max(1\,max(r(X\,Y)\,max(g(X\,Y)\,b(X\,Y))))':a='max(r(X\,Y)\,max(g(X\,Y)\,b(X\,Y)))*pow(min(1\,min(X-205\,1393-X)/360)\,1.6)*gte(X\,205)*lte(X\,1393)'" src/backdrop/floor-dark.png
#       ffmpeg -i floor_light.png -vf "format=rgba,geq=r='255-255*(255-r(X\,Y))/max(1\,(255-min(r(X\,Y)\,min(g(X\,Y)\,b(X\,Y)))))':g='255-255*(255-g(X\,Y))/max(1\,(255-min(r(X\,Y)\,min(g(X\,Y)\,b(X\,Y)))))':b='255-255*(255-b(X\,Y))/max(1\,(255-min(r(X\,Y)\,min(g(X\,Y)\,b(X\,Y)))))':a='(255-min(r(X\,Y)\,min(g(X\,Y)\,b(X\,Y))))*pow(min(1\,min(X-205\,1393-X)/360)\,1.6)*gte(X\,205)*lte(X\,1393)'" src/backdrop/floor-light.png
import bpy, sys

args = sys.argv[sys.argv.index("--") + 1:]
out_file = args[0]
DARK = args[1] == "dark"

WIDTH, HEIGHT = 1600, 120  # a wide, low strip; the app stretches it to the card's width


def lin(hexstr):
    """Turns a #rrggbb color into the linear RGBA Blender's shaders expect."""
    def ch(c):
        c /= 255
        return c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4
    return tuple(ch(int(hexstr[i:i + 2], 16)) for i in (1, 3, 5)) + (1,)


bpy.ops.wm.read_factory_settings(use_empty=True)
scene = bpy.context.scene

# the floor: the film's glossy black, or the light theme's warm ivory
bpy.ops.mesh.primitive_plane_add(size=60)
floor = bpy.context.active_object
fm = bpy.data.materials.new("floor")
fm.use_nodes = True
fp = fm.node_tree.nodes["Principled BSDF"]
fp.inputs["Base Color"].default_value = lin("#000000") if DARK else lin("#ffffff")
fp.inputs["Roughness"].default_value = 0.16 if DARK else 0.26
fp.inputs["Coat Weight"].default_value = 0.6
floor.data.materials.append(fm)

# the light: a long thin gold bar lying just above the floor, as wide as the card
bpy.ops.mesh.primitive_cube_add(location=(0, 0, 0.02))
strip = bpy.context.active_object
strip.scale = (2.4, 0.015, 0.015)  # ends well inside the frame, so the light fades out at both sides
sm = bpy.data.materials.new("strip")
sm.use_nodes = True
nodes = sm.node_tree.nodes
nodes.clear()
glow = nodes.new("ShaderNodeEmission")
glow.inputs["Color"].default_value = lin("#d6b47a") if DARK else lin("#8a6420")
glow.inputs["Strength"].default_value = 5 if DARK else 0.9
out = nodes.new("ShaderNodeOutputMaterial")
sm.node_tree.links.new(glow.outputs[0], out.inputs["Surface"])
strip.data.materials.append(sm)

world = bpy.data.worlds.new("sky")
world.use_nodes = True
world.node_tree.nodes["Background"].inputs["Color"].default_value = lin("#000000") if DARK else lin("#ffffff")
world.node_tree.nodes["Background"].inputs["Strength"].default_value = 0.0 if DARK else 1.0
scene.world = world

# a low camera behind the light looking across the floor toward it
bpy.ops.object.camera_add(location=(0, -9, 0.55), rotation=(1.5, 0, 0))
cam = bpy.context.active_object
cam.data.lens = 50
scene.camera = cam

scene.render.engine = "CYCLES"
scene.cycles.samples = 64
scene.cycles.use_denoising = True
scene.render.resolution_x, scene.render.resolution_y = WIDTH, HEIGHT
scene.view_settings.view_transform = "AgX" if DARK else "Standard"
scene.render.filepath = out_file
bpy.ops.render.render(write_still=True)
