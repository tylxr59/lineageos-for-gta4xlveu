import importlib.machinery
import importlib.util
from pathlib import Path
from types import SimpleNamespace
import unittest
from unittest.mock import Mock, patch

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


class Codec2Audio(unittest.TestCase):
    def setUp(self):
        self.runner = smoke.Smoke(SimpleNamespace(serial=None, work='unused'))
        self.result = dict(mime='audio/eac3', decoder='c2.ffmpeg.eac3.decoder',
                           input_samples=32, pcm_frames=49152, peak=1234, eos=True)

    @patch('builtins.print', new=Mock())
    def test_hd_discovery_separates_format_and_profile_lookups(self):
        hd = 'c2.ffmpeg.dts.hd.decoder'
        selected = {'truehd': 'c2.ffmpeg.truehd.decoder', 'truehd.media3': 'c2.ffmpeg.truehd.media3.decoder',
                    'dts.hd': hd, 'hra': hd, 'ma': hd}
        for key in selected:
            for decoder in (None, 'c2.ffmpeg.dts.decoder', selected[key]):
                with self.subTest(key=key, decoder=decoder):
                    result = selected.copy()
                    if decoder is None:
                        del result[key]
                    else:
                        result[key] = decoder
                    self.runner.probe = Mock(return_value=result)
                    self.runner.check_hd_discovery()
                    self.runner.probe.assert_called_once_with('hd-discovery')
                    self.assertEqual([r['status'] for r in self.runner.results[-5:]],
                                     ['PASS' if result.get(k) == v else 'FAIL' for k, v in selected.items()])

    @patch('builtins.print', new=Mock())
    @patch.object(smoke.subprocess, 'run')
    def test_requires_selected_decoder_and_complete_pcm(self, run):
        for change in ({}, {'decoder': 'other'}, {'mime': 'audio/ac3'}, {'peak': 0},
                       {'eos': False}, {'input_samples': 31}, {'pcm_frames': 47616}):
            with self.subTest(change=change):
                self.runner.probe = Mock(return_value={**self.result, **change})
                self.runner.check_surround('eac3')
                self.runner.probe.assert_called_once_with(
                    'decode-audio', f'{smoke.DEVICE_MEDIA}/eac3.mp4', timeout=35)
                self.assertEqual(self.runner.results[-1]['status'], 'FAIL' if change else 'PASS')

    @patch('builtins.print', new=Mock())
    @patch.object(smoke.subprocess, 'run')
    def test_dts_core_from_matroska(self, run):
        result = dict(self.result, mime='audio/vnd.dts', decoder='c2.ffmpeg.dts.decoder',
                      input_samples=96)
        for change in ({}, {'mime': 'audio/vnd.dts.hd'}, {'input_samples': 95},
                       {'pcm_frames': 48640}, {'decoder': 'other'}, {'eos': False}):
            with self.subTest(change=change):
                self.runner.probe = Mock(return_value={**result, **change})
                self.runner.check_surround('dts')
                self.runner.probe.assert_called_once_with(
                    'decode-audio', f'{smoke.DEVICE_MEDIA}/dts.mka', timeout=35)
                self.assertEqual(self.runner.results[-1]['status'], 'FAIL' if change else 'PASS')


if __name__ == '__main__':
    unittest.main()
