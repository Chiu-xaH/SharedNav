package com.xah.container.util.shader

private const val BOTTOM_SHADER_CODE = """
    uniform shader content;
    uniform float2 size;
    uniform float stretch;

    half4 main(float2 coord) {
        float y = clamp(coord.y, 0.0, size.y + stretch);
        float t = y / size.y;
        float k = stretch / size.y;
        float sourceY = size.y * (2.0 * t / (1.0 + sqrt(1.0 + 4.0 * k * t)));
        return content.eval(float2(coord.x, sourceY));
    }
"""

private const val END_SHADER_CODE = """
    uniform shader content;
    uniform float2 size;
    uniform float stretch;

    half4 main(float2 coord) {
        float x = clamp(coord.x, 0.0, size.x + stretch);
        float t = x / size.x;
        float k = stretch / size.x;
        float sourceX = size.x * (2.0 * t / (1.0 + sqrt(1.0 + 4.0 * k * t)));
        return content.eval(float2(sourceX, coord.y));
    }
"""

private const val START_SHADER_CODE = """
    uniform shader content;
    uniform float2 size;
    uniform float stretch;

    half4 main(float2 coord) {
        float x = clamp(coord.x, 0.0, size.x + stretch);
        float t = (size.x + stretch - x) / size.x;
        float k = stretch / size.x;
        float sourceX = size.x * (2.0 * t / (1.0 + sqrt(1.0 + 4.0 * k * t)));
        return content.eval(float2(size.x - sourceX, coord.y));
    }
"""

private const val TOP_SHADER_CODE = """
    uniform shader content;
    uniform float2 size;
    uniform float stretch;

    half4 main(float2 coord) {
        float y = clamp(coord.y, 0.0, size.y + stretch);
        float t = (size.y + stretch - y) / size.y;
        float k = stretch / size.y;
        float sourceY = size.y * (2.0 * t / (1.0 + sqrt(1.0 + 4.0 * k * t)));
        return content.eval(float2(coord.x, size.y - sourceY));
    }
"""
