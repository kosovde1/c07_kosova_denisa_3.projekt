package graphics.rasterizer;

import transforms.Point3D;

import java.util.Optional;

/**
 * Performs strict line clipping in homogeneous coordinates
 * before perspective division.
 */
public final class LineClipper {

    public record ClippedSegment(Point3D start, Point3D end) {}

    public static Optional<ClippedSegment> clip(Point3D start, Point3D end) {

        // Reject the entire line if either endpoint is outside the clip volume.
        if (!isInside(start) || !isInside(end)) {
            return Optional.empty();
        }

        // Both endpoints are inside, so the line remains unchanged.
        return Optional.of(new ClippedSegment(start, end));
    }
    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- */

    // Check whether the point lies inside the homogeneous clip volume.
    public static boolean isInside(Point3D point) {
        double x = point.getX();
        double y = point.getY();
        double z = point.getZ();
        double w = point.getW();

        return w > 0 && x >= -w && x <= w
                && y >= -w && y <= w
                && z >= 0  && z <= w;
    }
}
