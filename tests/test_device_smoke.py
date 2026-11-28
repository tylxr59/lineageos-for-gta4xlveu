import importlib.machinery
import importlib.util
from pathlib import Path
import unittest

PATH = Path(__file__).resolve().parent.parent / 'tools/device-smoke'
loader = importlib.machinery.SourceFileLoader('device_smoke', str(PATH))
spec = importlib.util.spec_from_loader('device_smoke', loader)
smoke = importlib.util.module_from_spec(spec)
loader.exec_module(smoke)

LOG = '''\
[   50.7] audit: type=1400 audit(1:2): avc:  denied  { read } for comm="camera" name="u:object_r:system_prop:s0" dev="tmpfs" ino=1 scontext=u:r:hal_camera_default:s0 tcontext=u:object_r:system_prop:s0 tclass=file permissive=0
[   50.8] audit: type=1400 audit(1:3): avc:  denied  { read } for comm="camera" scontext=u:r:hal_camera_default:s0 tcontext=u:object_r:system_prop:s0 tclass=file permissive=0
[   51.0] avc:  denied  { find } for pid=1 uid=1 name=netd scontext=u:r:shell:s0 tcontext=u:object_r:netd_service:s0 tclass=service_manager permissive=0
[   50.732908] mem_cgroup_update_lru_size(00000000d5ad5ba3, 1, -1): lru_size -1
[   50.732934] WARNING: CPU: 6 PID: 1560 at mm/memcontrol.c:1002 mem_cgroup_update_lru_size+0xc0/0xc8
[   50.732934] WARNING: CPU: 6 PID: 1560 at mm/memcontrol.c:1002 mem_cgroup_update_lru_size+0xc0/0xc8
[    4.1] WARNING: CPU: 5 PID: 1 at drivers/base/power/wakeup.c:211 wakeup_source_add+0xb8/0xc0
'''


class KernelLogSummary(unittest.TestCase):
    def test_groups_denials_by_domains_and_class(self):
        denials, _, _ = smoke.summarize_kernel_log(LOG)
        self.assertEqual(denials, {'hal_camera_default→system_prop:file': 2, 'shell→netd_service:service_manager': 1})

    def test_deduplicates_warning_sites_and_finds_no_fatal(self):
        _, fatal, sites = smoke.summarize_kernel_log(LOG)
        self.assertEqual(fatal, [])
        self.assertEqual(sites, [('drivers/base/power/wakeup.c:211', 'wakeup_source_add'),
                                 ('mm/memcontrol.c:1002', 'mem_cgroup_update_lru_size')])

    def test_reports_oops(self):
        _, fatal, _ = smoke.summarize_kernel_log('[ 9.0] Unable to handle kernel NULL pointer dereference at 0\n')
        self.assertEqual(len(fatal), 1)


if __name__ == '__main__':
    unittest.main()
