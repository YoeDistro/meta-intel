# Enable the NPU plugin on Intel machines. It needs level-zero (meta-intel) and
# the NPU driver and compiler (linux-npu-driver, intel-npu-compiler).
PACKAGECONFIG:append:intel-x86-common = " npu"
