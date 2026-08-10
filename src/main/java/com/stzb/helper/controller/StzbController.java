package com.stzb.helper.controller;

import com.stzb.helper.config.StzbProperties;
import com.stzb.helper.global.GlobalVariables;
import com.stzb.helper.global.LogWriter;
import com.stzb.helper.global.Response;
import com.stzb.helper.model.*;
import com.stzb.helper.npcap.NpcapService;
import com.stzb.helper.service.StzbService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api")
public class StzbController {

    @Autowired
    private StzbService stzbService;

    @Autowired
    private NpcapService npcapService;

    @Autowired
    private com.stzb.helper.service.ProtocolDiscoveryService protocolDiscoveryService;

    @Autowired
    private com.stzb.helper.service.HeroDictionaryService heroDictionaryService;

    @Autowired
    private com.stzb.helper.service.StzbCatalogService stzbCatalogService;

    @Autowired
    private StzbProperties stzbProperties;

    @PostMapping("/login")
    public ResponseEntity<Response> login(@RequestBody Map<String, String> body) {
        try {
            String username = body != null ? body.get("username") : null;
            String password = body != null ? body.get("password") : null;
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                return ResponseEntity.ok(Response.error(401, "用户名或密码不能为空"));
            }
            StzbProperties.Login login = stzbProperties.getLogin();
            if (Objects.equals(username, login.getUsername()) && Objects.equals(password, login.getPassword())) {
                Map<String, String> data = new HashMap<>();
                data.put("username", username);
                return ResponseEntity.ok(Response.success(data, "登录成功"));
            }
            return ResponseEntity.ok(Response.error(401, "用户名或密码错误"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("登录失败: " + e.getMessage()));
        }
    }

    @GetMapping("/teamUser")
    public ResponseEntity<Response> getTeamUser(@RequestParam(required = false) String group) {
        try {
            List<TeamUser> users = stzbService.getTeamUser(group);
            return ResponseEntity.ok(Response.success(users));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/teamGroup")
    public ResponseEntity<Response> getTeamGroup() {
        try {
            List<String> groups = stzbService.getTeamGroup();
            return ResponseEntity.ok(Response.success(groups));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/task")
    public ResponseEntity<Response> createTask(@RequestBody Map<String, Object> params) {
        try {
            String name = (String) params.get("name");
            int tasktime = ((Number) params.get("time")).intValue();
            List<String> target = (List<String>) params.get("target");
            List<String> taskpos = (List<String>) params.get("pos");

            Task task = stzbService.createTask(name, tasktime, target, taskpos);
            return ResponseEntity.ok(Response.success(task, "创建任务成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("创建任务失败: " + e.getMessage()));
        }
    }

    @GetMapping("/task")
    public ResponseEntity<Response> getTaskList() {
        try {
            List<Task> tasks = stzbService.getTaskList();
            return ResponseEntity.ok(Response.success(tasks));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/groupStats")
    public ResponseEntity<Response> getGroupStats(@RequestParam(required = false) String group) {
        try {
            return ResponseEntity.ok(Response.success(stzbService.getGroupStats(group)));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/groupWu")
    public ResponseEntity<Response> getGroupWu() {
        try {
            Map<String, Object> stats = stzbService.getGroupWu();
            return ResponseEntity.ok(Response.success(stats.get("data")));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @DeleteMapping("/task/{id}")
    public ResponseEntity<Response> deleteTask(@PathVariable int id) {
        try {
            stzbService.deleteTask(id);
            return ResponseEntity.ok(Response.success(null, "删除任务成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("删除任务失败: " + e.getMessage()));
        }
    }

    @PostMapping("/report/enable")
    public ResponseEntity<Response> enableGetReport(@RequestBody(required = false) Map<String, Integer> params) {
        try {
            int pos = 0;
            if (params != null && params.get("pos") != null) {
                pos = params.get("pos");
            }
            stzbService.enableGetReport(pos);
            String msg = pos == 0 ? "开启获取战报成功(全部坐标)" : "开启获取战报成功(仅 wid=" + pos + ")";
            return ResponseEntity.ok(Response.success(null, msg));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/report/disable")
    public ResponseEntity<Response> disableGetReport() {
        try {
            stzbService.disableGetReport();
            return ResponseEntity.ok(Response.success(null, "停止获取战报"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/report/count")
    public ResponseEntity<Response> getReportNumByTaskId(@RequestParam int id) {
        try {
            long count = stzbService.getReportNumByTaskId(id);
            Map<String, Long> result = new HashMap<>();
            result.put("count", count);
            return ResponseEntity.ok(Response.success(result));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/report/statistics")
    public ResponseEntity<Response> statisticsReport(@RequestBody Map<String, Integer> params) {
        try {
            int id = params.get("id");
            stzbService.statisticsReport(id);
            return ResponseEntity.ok(Response.success(null, "统计完成"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/task/{id}")
    public ResponseEntity<Response> getTask(@PathVariable int id) {
        try {
            var task = stzbService.getTask(id);
            if (task.isEmpty()) {
                return ResponseEntity.ok(Response.error("任务不存在"));
            }
            return ResponseEntity.ok(Response.success(task.get()));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/task/report/delete")
    public ResponseEntity<Response> deleteTaskReport(@RequestBody Map<String, Integer> params) {
        try {
            int id = params.get("id");
            stzbService.deleteTaskReport(id);
            return ResponseEntity.ok(Response.success(null, "清理战报成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/battleReport/enable")
    public ResponseEntity<Response> enableGetBattleReport() {
        try {
            stzbService.enableGetBattleReport();
            return ResponseEntity.ok(Response.success(null, "开启获取详细战报成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/battleReport/disable")
    public ResponseEntity<Response> disableGetBattleReport() {
        try {
            stzbService.disableGetBattleReport();
            return ResponseEntity.ok(Response.success(null, "关闭获取详细战报成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/bookData/enable")
    public ResponseEntity<Response> enableBookData() {
        try {
            stzbService.enableBookData();
            return ResponseEntity.ok(Response.success(null, "开启主公簿数据推送成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/bookData/disable")
    public ResponseEntity<Response> disableBookData() {
        try {
            stzbService.disableBookData();
            return ResponseEntity.ok(Response.success(null, "关闭主公簿数据推送成功"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/dbList")
    public ResponseEntity<Response> getDbList() {
        try {
            return ResponseEntity.ok(Response.success(java.util.Collections.emptyList(), "MySQL 模式下不支持数据库切换"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("获取数据库列表失败: " + e.getMessage()));
        }
    }

    @GetMapping("/land/info")
    public ResponseEntity<Response> getLandInfo(
            @RequestParam(required = false) Integer wid,
            @RequestParam(required = false) Integer pos,
            @RequestParam(required = false) Integer x,
            @RequestParam(required = false) Integer y) {
        try {
            Map<String, Object> data = protocolDiscoveryService.getLandInfo(wid, pos, x, y);
            if (data == null) {
                return ResponseEntity.ok(Response.error("暂无该土地/要塞数据，请先在游戏里点击对应坐标"));
            }
            return ResponseEntity.ok(Response.success(data));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/landTeams")
    public ResponseEntity<Response> getLandTeams(@RequestParam(required = false) Integer pos) {
        try {
            Map<String, Object> data = protocolDiscoveryService.getLandTeams(pos);
            if (pos != null && data == null) {
                return ResponseEntity.ok(Response.error("该坐标暂无队伍数据，请先在游戏里点击该土地/要塞/主城"));
            }
            return ResponseEntity.ok(Response.success(data));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/capture/protocols")
    public ResponseEntity<Response> listCapturedProtocols() {
        try {
            return ResponseEntity.ok(Response.success(protocolDiscoveryService.listProtocols()));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/capture/protocol/{cmdId}")
    public ResponseEntity<Response> getCapturedProtocol(@PathVariable int cmdId) {
        try {
            Map<String, Object> data = protocolDiscoveryService.getProtocolLatest(cmdId);
            if (data == null) {
                return ResponseEntity.ok(Response.error("尚未捕获到 cmdId=" + cmdId + " 的数据"));
            }
            return ResponseEntity.ok(Response.success(data));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/hero")
    public ResponseEntity<Response> listHeroes(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String country) {
        try {
            if ((name != null && !name.isBlank()) || (country != null && !country.isBlank())) {
                return ResponseEntity.ok(Response.success(stzbCatalogService.searchHeroes(name, country)));
            }
            Map<String, Object> result = new HashMap<>();
            result.put("catalog", stzbCatalogService.catalogStats());
            result.put("learned_runtime", heroDictionaryService.listAll());
            result.put("hint", "查官网武将用 ?name=曹彰 或 /api/hero/100683；learned_runtime 为补充映射");
            return ResponseEntity.ok(Response.success(result));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/hero/unknown")
    public ResponseEntity<Response> getUnknownHeroIds() {
        try {
            return ResponseEntity.ok(Response.success(heroDictionaryService.getUnknownTypeIds()));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/hero/lookup")
    public ResponseEntity<Response> lookupHeroes(@RequestParam String ids) {
        try {
            List<Long> idList = Arrays.stream(ids.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .map(Long::parseLong)
                    .toList();
            return ResponseEntity.ok(Response.success(heroDictionaryService.lookupIds(idList)));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("ids 格式错误，示例: /api/hero/lookup?ids=100024,100683"));
        }
    }

    @GetMapping("/hero/{heroId}")
    public ResponseEntity<Response> getHero(@PathVariable long heroId) {
        try {
            Map<String, Object> data = heroDictionaryService.getHeroView(heroId);
            if (data == null) {
                return ResponseEntity.ok(Response.error("stzb_heroes 无 id=" + heroId
                        + "（若是 runtime ID 可 POST /api/hero 手动补录）"));
            }
            return ResponseEntity.ok(Response.success(data));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/skill/{skillId}")
    public ResponseEntity<Response> getSkill(@PathVariable long skillId) {
        try {
            return stzbCatalogService.findSkill(skillId)
                    .map(s -> ResponseEntity.ok(Response.success(stzbCatalogService.skillToMap(s))))
                    .orElseGet(() -> ResponseEntity.ok(Response.error("stzb_skills 无 id=" + skillId)));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/skill")
    public ResponseEntity<Response> searchSkills(@RequestParam(required = false) String name) {
        try {
            if (name == null || name.isBlank()) {
                return ResponseEntity.ok(Response.success(stzbCatalogService.catalogStats()));
            }
            return ResponseEntity.ok(Response.success(stzbCatalogService.searchSkills(name)));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/gear/{gearId}")
    public ResponseEntity<Response> getGear(@PathVariable long gearId) {
        try {
            return stzbCatalogService.findGear(gearId)
                    .map(g -> ResponseEntity.ok(Response.success(stzbCatalogService.gearToMap(g))))
                    .orElseGet(() -> ResponseEntity.ok(Response.error("stzb_gears 无 id=" + gearId)));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/gear")
    public ResponseEntity<Response> searchGears(@RequestParam(required = false) String name) {
        try {
            if (name == null || name.isBlank()) {
                return ResponseEntity.ok(Response.success(stzbCatalogService.catalogStats()));
            }
            return ResponseEntity.ok(Response.success(stzbCatalogService.searchGears(name)));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/catalog/stats")
    public ResponseEntity<Response> catalogStats() {
        try {
            return ResponseEntity.ok(Response.success(stzbCatalogService.catalogStats()));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @PostMapping("/hero")
    public ResponseEntity<Response> learnHero(@RequestBody Map<String, Object> body) {
        try {
            long heroId = ((Number) body.get("hero_id")).longValue();
            String heroName = (String) body.get("hero_name");
            Integer level = body.get("level") instanceof Number n ? n.intValue() : null;
            Integer star = body.get("star") instanceof Number n ? n.intValue() : null;
            if (stzbCatalogService.findHero(heroId).isPresent()) {
                return ResponseEntity.ok(Response.success(
                        heroDictionaryService.getHeroView(heroId),
                        "该ID已在官网库 stzb_heroes，无需手动补录"));
            }
            HeroReference ref = heroDictionaryService.learn(heroId, heroName, "manual", null, level, star, null);
            if (ref == null) {
                return ResponseEntity.ok(Response.error("hero_name 无效，或该ID已在官网库"));
            }
            return ResponseEntity.ok(Response.success(ref, "runtime 映射已保存"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("请传 JSON: {\"hero_id\":15875,\"hero_name\":\"武将名\"}"));
        }
    }

    @PostMapping("/hero/purge")
    public ResponseEntity<Response> purgeInvalidHeroes() {
        try {
            int removed = heroDictionaryService.purgeInvalidEntries();
            Map<String, Object> result = new HashMap<>();
            result.put("removed", removed);
            result.put("catalog", stzbCatalogService.catalogStats());
            result.put("learned_runtime", heroDictionaryService.listAll());
            return ResponseEntity.ok(Response.success(result, "已清理冗余学习记录"));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/capture/status")
    public ResponseEntity<Response> getCaptureStatus() {
        try {
            return ResponseEntity.ok(Response.success(npcapService.getCaptureStatus()));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/logs")
    public ResponseEntity<Response> getLogs() {
        try {
            List<String> logs = LogWriter.getInstance().getLogs();
            return ResponseEntity.ok(Response.success(logs));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/version")
    public ResponseEntity<Response> getVersion() {
        try {
            return ResponseEntity.ok(Response.success(GlobalVariables.VERSION));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error(e.getMessage()));
        }
    }

    @GetMapping("/playerTeam")
    public ResponseEntity<Response> getPlayerTeam(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String uname,
            @RequestParam(defaultValue = "") String idu,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int pageSize) {
        try {
            Map<String, Object> result = stzbService.getPlayerTeam(name, uname, idu, page, pageSize);
            return ResponseEntity.ok(Response.success(result));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("查询失败: " + e.getMessage()));
        }
    }

    @GetMapping("/bookData")
    public ResponseEntity<Response> getBookData() {
        try {
            return ResponseEntity.ok(Response.success(stzbService.getBookDataList()));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("查询主公簿数据失败: " + e.getMessage()));
        }
    }

    @GetMapping("/teamWinRate")
    public ResponseEntity<Response> getTeamWinRate(
            @RequestParam(defaultValue = "") String name,
            @RequestParam(defaultValue = "") String uname,
            @RequestParam(defaultValue = "") String idu,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int pageSize,
            @RequestParam(defaultValue = "15") int minLevel,
            @RequestParam(defaultValue = "10000") int minHp) {
        try {
            Map<String, Object> result = stzbService.getTeamWinRate(name, uname, idu, page, pageSize, minLevel, minHp);
            return ResponseEntity.ok(Response.success(result));
        } catch (Exception e) {
            return ResponseEntity.ok(Response.error("查询失败: " + e.getMessage()));
        }
    }
}