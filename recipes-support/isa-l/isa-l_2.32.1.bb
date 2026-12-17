SUMMARY  = "Intelligent Storage Acceleration Library"
DESCRIPTION = "ISA-L is a collection of optimized low-level functions \
targeting storage applications."
LICENSE  = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://LICENSE;md5=2476688d0948d4a3f7c69473a603540d"
SECTION = "lib"

inherit autotools pkgconfig

# The assembly sources include "include/crc.inc" relative to the top of the
# source tree, which nasm only finds when building in-tree.
B = "${S}"

SRCREV = "7c3479e0a9dac17f448603ec1ad64c7c625f530c"
SRC_URI = "git://github.com/intel/isa-l.git;branch=master;protocol=https"

# Since 2.32.1 the igzip command line tool is only built on request
EXTRA_OECONF += "--enable-programs"

DEPENDS = "nasm-native"
AS[unexport] = "True"

TARGET_CC_ARCH += "${LDFLAGS}"

COMPATIBLE_HOST = '(x86_64).*-linux'
