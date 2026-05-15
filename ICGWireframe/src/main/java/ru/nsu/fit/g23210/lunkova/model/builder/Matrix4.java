package ru.nsu.fit.g23210.lunkova.model.builder;

import ru.nsu.fit.g23210.lunkova.model.segment.Point3D;
import ru.nsu.fit.g23210.lunkova.model.segment.Point4D;

public class Matrix4 {
    private final double[][] m;

    public Matrix4() {
        m = new double[4][4];
    }

    public static Matrix4 identity() {
        Matrix4 result = new Matrix4();
        for (int i = 0; i < 4; i++) {
            result.m[i][i] = 1.0;
        }
        return result;
    }

    public static Matrix4 rotationX(double angle) {
        Matrix4 result = identity();
        double c = Math.cos(angle);
        double s = Math.sin(angle);

        result.m[1][1] = c;
        result.m[1][2] = -s;
        result.m[2][1] = s;
        result.m[2][2] = c;

        return result;
    }

    public static Matrix4 rotationY(double angle) {
        Matrix4 result = identity();
        double c = Math.cos(angle);
        double s = Math.sin(angle);

        result.m[0][0] = c;
        result.m[0][2] = s;
        result.m[2][0] = -s;
        result.m[2][2] = c;

        return result;
    }

    public static Matrix4 rotationZ(double angle) {
        Matrix4 result = identity();
        double c = Math.cos(angle);
        double s = Math.sin(angle);

        result.m[0][0] = c;
        result.m[0][1] = -s;
        result.m[1][0] = s;
        result.m[1][1] = c;

        return result;
    }

    public Matrix4 multiply(Matrix4 other) {
        Matrix4 result = new Matrix4();

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                double sum = 0.0;
                for (int k = 0; k < 4; k++) {
                    sum += this.m[i][k] * other.m[k][j];
                }
                result.m[i][j] = sum;
            }
        }

        return result;
    }

    public Point3D transform(Point3D p) {
        Point4D r = transform(new Point4D(p.x, p.y, p.z, 1.0));
        return new Point3D(r.x, r.y, r.z);
    }

    public Point4D transform(Point4D p) {
        double[] v = {p.x, p.y, p.z, p.w};
        double[] r = new double[4];

        for (int i = 0; i < 4; i++) {
            double sum = 0.0;
            for (int j = 0; j < 4; j++) {
                sum += m[i][j] * v[j];
            }
            r[i] = sum;
        }

        return new Point4D(r[0], r[1], r[2], r[3]);
    }

    public static Matrix4 lookAt(Point3D eye, Point3D center, Point3D up) {
        double fx = center.x - eye.x;
        double fy = center.y - eye.y;
        double fz = center.z - eye.z;
        double fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
        fx /= fl;
        fy /= fl;
        fz /= fl;

        double upx = up.x;
        double upy = up.y;
        double upz = up.z;
        double ul = Math.sqrt(upx * upx + upy * upy + upz * upz);
        upx /= ul;
        upy /= ul;
        upz /= ul;

        double sx = fy * upz - fz * upy;
        double sy = fz * upx - fx * upz;
        double sz = fx * upy - fy * upx;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        sx /= sl;
        sy /= sl;
        sz /= sl;

        double ux = sy * fz - sz * fy;
        double uy = sz * fx - sx * fz;
        double uz = sx * fy - sy * fx;

        Matrix4 result = identity();

        result.m[0][0] = sx;
        result.m[0][1] = sy;
        result.m[0][2] = sz;
        result.m[0][3] = -(sx * eye.x + sy * eye.y + sz * eye.z);

        result.m[1][0] = ux;
        result.m[1][1] = uy;
        result.m[1][2] = uz;
        result.m[1][3] = -(ux * eye.x + uy * eye.y + uz * eye.z);

        result.m[2][0] = -fx;
        result.m[2][1] = -fy;
        result.m[2][2] = -fz;
        result.m[2][3] = (fx * eye.x + fy * eye.y + fz * eye.z);

        return result;
    }

    public static Matrix4 perspectiveFrustum(double zn, double zf, double sw, double sh) {
        Matrix4 result = new Matrix4();

        result.m[0][0] = 2.0 * zn / sw;
        result.m[1][1] = 2.0 * zn / sh;
        result.m[2][2] = -(zf + zn) / (zf - zn);
        result.m[2][3] = -(2.0 * zf * zn) / (zf - zn);
        result.m[3][2] = -1.0;

        return result;
    }
}