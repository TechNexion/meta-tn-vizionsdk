require recipes-vizionsdk/vizionsdk.inc

# From v26.12.1 the SDK is MIT. libVizionSDK also compiles in the media device
# helpers taken from libcamera (platform/linux/media_device, LGPL-2.1-or-later).
# vizionsdk.inc stays CLOSED because vizionviewer.bb shares it.
LICENSE = "MIT & LGPL-2.1-or-later"
LICENSE_FLAGS = ""
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/MIT;md5=0835ade698e0bcf8506ecda2f7b4f302 \
                    file://${COMMON_LICENSE_DIR}/LGPL-2.1-or-later;md5=2a4f4fd2128ea2f65047ee63fbca9f68"

SRC_URI += "file://88-cyusb.rules"

RDEPENDS:${PN} = "libusb1 udev bash"

S = "${UNPACKDIR}"

COMPATIBLE_HOST = "aarch64.*-linux"

do_configure[noexec] = "1"
do_compile[noexec] = "1"

# Keep the upstream Debian package monolithic. The TechNexion-hosted
# vizionsdk .deb owns headers in the main package, so splitting these files into
# vizionsdk-dev in the Yocto image makes local apt upgrades fail on overwrite.
PACKAGES = "${PN}"

# Main package: runtime libraries, development files, udev rules, and data files
FILES:${PN} = "${libdir}/libVizionSDK.so.* \
               ${libdir}/libVizionSDK.so \
               ${libdir}/cmake/vizionsdk/* \
               ${libdir}/pkgconfig/* \
               ${includedir}/* \
               ${sysconfdir}/udev/rules.d/88-cyusb.rules \
               ${datadir}/vizionsdk/* \
               ${bindir}/vizion-ctl \
"

INSANE_SKIP:${PN} += "already-stripped ldflags file-rdeps dev-so"

# Don't try to strip or create debug packages
INHIBIT_PACKAGE_DEBUG_SPLIT = "1"
INHIBIT_PACKAGE_STRIP = "1"

do_install() {
    cd ${UNPACKDIR}
    # Extract the .deb using ar
    ar x vizionsdk.deb
    # Extract data.tar.* without preserving ownership
    tar --no-same-owner -xf data.tar.* -C ${D}
    rm -f control.tar.* data.tar.* debian-binary

    # Install configurations of Cypress USB
    install -D -t ${D}${sysconfdir}/udev/rules.d -m 0644 ${UNPACKDIR}/88-cyusb.rules
}
