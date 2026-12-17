SUMMARY = "Slim Bootloader Host Tools"
DESCRIPTION = "Native host tools to generate the container images in a \
binary file format understood by Slim Bootloader to load and initialize\
Operating Systems or Hypervisors."
HOMEPAGE = "https://slimbootloader.github.io/tools/index.html"

SRC_URI = "git://github.com/slimbootloader/slimbootloader;protocol=https;branch=master"
SRCREV = "edeb956ccf6dfa4b1519e87d1d3dc175264883cd"
PV = "0.0.0+git${SRCPV}"

# Upstream tags releases as SBL_YY.MM (e.g. SBL_26.06).
UPSTREAM_CHECK_GITTAGREGEX = "^SBL_(?P<pver>\d+(\.\d+)+)$"

LICENSE = "BSD-2-Clause-Patent"
LIC_FILES_CHKSUM = "file://LICENSE;md5=ef7fba7be2819ac13aaf5d0f842ce5d9"

inherit python3native
BBCLASSEXTEND = "native"

do_configure[noexec] = "True"
do_compile[noexec] = "True"
do_install() {
	install -m 755 -d ${D}${libexecdir}/slimboot/Tools
	install -m 755 ${S}/BootloaderCorePkg/Tools/*.py ${D}${libexecdir}/slimboot/Tools
}
