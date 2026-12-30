package com.ruoyi.system.service.impl;

import com.ruoyi.common.pojo.DemocraticEvaluation;
import com.ruoyi.common.pojo.Publish;
import com.ruoyi.common.pojo.PublishVO;
import com.ruoyi.common.pojo.Total;
import com.ruoyi.system.mapper.PublishaMapper;
import com.ruoyi.system.mapper.TotalMapper;
import com.ruoyi.system.service.PublishaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PublishaServiceImpl implements PublishaService {
    @Autowired
    private PublishaMapper publishaMapper;
    @Autowired
    private TotalMapper totalMapper;

    @Override
    public List<Publish> getAll(Publish publish) {
        return publishaMapper.getAll(publish);
    }

    @Override
    public List<Publish> getAll1(Publish publish) {
        return publishaMapper.getAll1(publish);
    }
    @Override
    public List<Publish> getAll2(Publish publish) {
        return publishaMapper.getAll2(publish);
    }

    @Override
    public Publish getOne(Publish publish) {
        return publishaMapper.getOne(publish);
    }

    @Override
    public void handleAdd(Integer id) {
        publishaMapper.handleAdd(id);
    }

    @Override
    public void handleDelete(Integer id) {
        publishaMapper.handleDelete(id);
    }

    @Override
    public void sets(Integer id) {
        publishaMapper.sets(id);
    }

    @Override
    public Publish getone(Integer id) {
        return publishaMapper.getone(id);
    }

    @Override
    public int addPublish(Publish publish) {
        Publish publish1= publishaMapper.getOne(publish);
        if (publish1 !=null){
            return 0;
        }
        int row =publishaMapper.addPublish(publish);
        return row;
    }

    @Override
    public int addPublish1(Publish publish) {
        Publish publish1= publishaMapper.getOne(publish);
        if (publish1 !=null){
            if (publish.getRemark()!=null && publish.getRemark()!="") {
                publishaMapper.updateRemark(publish);
            }
            Publish publish2= publishaMapper.getOne1(publish);
            if (publish2!=null){
                return 0;
            }
        }else {
            publishaMapper.addPublish(publish);
        }
        Publish one = publishaMapper.getOne(publish);
        publish.setRnId(one.getId());
        publishaMapper.addPublishs(publish);
        return 1;
    }

    @Override
    public List<PublishVO> getexport(Publish publish) {
        return publishaMapper.getexport(publish);
    }

    @Override
    public int checkExcellenceRate(Integer id, Integer voterId) {
        int count = publishaMapper.countMyDE(id, voterId);
        int countExcellence = publishaMapper.countMyExcellenceDE(id, voterId);
        if ((countExcellence + 1) * 2 > count) {
            return 1;
        }
        return 0;
    }

    @Override
    public int getExcellenceRate(Integer id, Integer voterId) {
        return publishaMapper.countMyExcellenceDE(id, voterId);
    }

    @Override
    public int getExcellenceRate1(Integer id, Integer voterId) {
        return publishaMapper.countMyExcellenceDE1(id, voterId);
    }

    @Override
    public List<DemocraticEvaluation> getDemoList(DemocraticEvaluation democraticEvaluation) {
        return publishaMapper.getDemoList(democraticEvaluation);
    }

    @Override
    public DemocraticEvaluation getOneDemo(DemocraticEvaluation democraticEvaluation) {
        return publishaMapper.getOneDemo(democraticEvaluation);
    }

    @Override
    public void deletePublic(Integer[] ids) {
        for (Integer id : ids) {
            List<Map<String, Object>> affected =
                    publishaMapper.listToRecalculate(id);

            String yearQuarter = publishaMapper.getPublishbyid(id);
            publishaMapper.deletePublic(id);
            int rowAll  = publishaMapper.deleteAll(id);   // 返回受影响行数
            int rowAll1 = publishaMapper.deleteAll1(id);  // 返回受影响行数

            if (rowAll > 0) {
                /* 3. 对每一个被波及的人重算总分 -------------------- */
                for (Map<String, Object> m : affected) {
                    Integer userId      = (Integer) m.get("userId");
                    // 复用下面抽出来的方法
                    recalculateTotal(userId, yearQuarter);
                }
            } else if (rowAll1 > 0) {
                publishaMapper.deleteScore(id,yearQuarter);
            }
        }
    }

    /**
     * 重算某员工某季度总分（身份加权逻辑同 submitEvaluation1）
     */
    private void recalculateTotal(Integer userId, String yearQuarter) {
        List<Publish> list = publishaMapper.getPublish(userId, yearQuarter);

        if (list == null || list.isEmpty()) {
            // 删光了，直接清 0
            Total t = totalMapper.selectById(userId, yearQuarter);
            if (t != null) {
                t.setQuiltScore(0.0);
                publishaMapper.updateTotal1(t);
            }
            return;
        }

        // 下面完全拷贝你 submitEvaluation1 里的加权逻辑
        boolean hasType1 = false, hasType2 = false, hasType3 = false, hasType5 = false;
        int countType4 = 0;
        double s1 = 0, s2 = 0, s3 = 0, s4 = 0, s5 = 0;

        for (Publish p : list) {
            switch (p.getIdentityType()) {
                case 1: hasType1 = true; s1 = p.getScore(); break;
                case 2: hasType2 = true; s2 = p.getScore(); break;
                case 3: hasType3 = true; s3 = p.getScore(); break;
                case 5: hasType5 = true; s5 = p.getScore(); break;
                case 4: countType4++; s4 += p.getScore(); break;
            }
        }

        double totalScore = 0;
        if (hasType1) {
            totalScore = s1 * 0.6;
            if (hasType3 && countType4 > 0) {
                totalScore += s3 * 0.2 + (s4 / countType4) * 0.2;
            } else if (hasType3) {
                totalScore += s3 * 0.4;
            } else if (countType4 > 0) {
                totalScore += (s4 / countType4) * 0.4;
            }
        } else if (hasType2 && hasType5) {
            totalScore = s5 * 0.6 + s2 * 0.4;
        } else {
            // 平分
            double sum = list.stream().mapToDouble(Publish::getScore).sum();
            totalScore = sum / list.size();
        }

        // 落库
        Total t = totalMapper.selectById(userId, yearQuarter);
        if (t == null) {
            t = new Total();
            t.setEmployeeId(userId);
            t.setYearQuarter(yearQuarter);
        }
        t.setQuiltScore(totalScore);
        if (t.getId() != null) {
            publishaMapper.updateTotal1(t);
        } else {
            totalMapper.insertTotal(t);
        }
    }

    @Override
    public List<Publish> getDE(Publish publish) {
        return publishaMapper.getDE(publish);
    }

    @Override
    public int submitEvaluation(Integer id, Integer userId, Integer voterId, Integer evaluationRating) {
        DemocraticEvaluation democraticEvaluation = publishaMapper.getOneDE(id, userId,voterId);
        Publish publish = new Publish();
        publish.setId(id);
        Publish one = publishaMapper.getOne(publish);
        one.setUserId(userId);
        List<Integer> role = publishaMapper.getRole(voterId);
        int scoreToAdd;
        int kind;
        int people =publishaMapper.getp();
        int good =  publishaMapper.getg(id, voterId);
        // 根据评价等级和是否有105角色来设置得分
        if (role.contains(105)) {
            kind = 1;
            if (evaluationRating == 4) {
                if (good>=people/2){
                    return 0;
                }
                scoreToAdd = 20;
            } else if (evaluationRating == 3) {
                scoreToAdd = 18;
            } else if (evaluationRating == 2) {
                scoreToAdd = 16;
            } else if (evaluationRating == 1) {
                scoreToAdd = 14;
            } else {
                // 处理无效的 evaluationRating 值
                scoreToAdd = 0; // 或抛出异常，具体取决于业务需求
            }
        } else {
            kind=2;
            if (evaluationRating == 4) {
                if (good>=people/2){
                    return 0;
                }
                scoreToAdd = 10;
            } else if (evaluationRating == 3) {
                scoreToAdd = 8;
            } else if (evaluationRating == 2) {
                scoreToAdd = 6;
            } else if (evaluationRating == 1) {
                scoreToAdd = 4;
            } else {
                // 处理无效的 evaluationRating 值
                scoreToAdd = 0; // 或抛出异常，具体取决于业务需求
            }
        }

        if (democraticEvaluation != null) {
            // 如果存在记录，直接更新
            publishaMapper.updataOneDE(id, userId, voterId, scoreToAdd,kind);
            // 更新后重新计算总分和平均分
            Integer count = publishaMapper.getCount(id, userId);
            Integer count1 = publishaMapper.getCount1(id, userId);
            Integer getAllS = publishaMapper.getAllS(id,userId); // 获取当前总分，确保类型为 Double
            Integer getAllS1 = publishaMapper.getAllS1(id,userId); // 获取当前总分，确保类型为 Double
            Double newTotalScore = getAllS != null  ? (double)getAllS/count : 0.0;
            Double newTotalScore1 = getAllS1 != null ? (double)getAllS1/count1 : 0.0;
            Double averageScore = newTotalScore + newTotalScore1;
            one.setScores(averageScore);
            publishaMapper.updateTotal(one);
            return 1;
        }
        Total total =totalMapper.selectById(userId,one.getYearQuarter());
        Integer getAllS = publishaMapper.getAllS(id,userId); // 获取当前总分，确保类型为 Double
        getAllS = (getAllS == null ? 0 : getAllS);
        Integer getAllS1 = publishaMapper.getAllS1(id,userId); // 获取当前总分，确保类型为 Double
        getAllS1 = (getAllS1 == null ? 0 : getAllS1);
        Integer count = publishaMapper.getCount(id, userId);
        Integer count1 = publishaMapper.getCount1(id, userId);
        if (total != null) {
            if (kind == 1){
                getAllS += scoreToAdd;
                count ++;
            }else {
                getAllS1 += scoreToAdd;
                count1 ++;
            }
            Double newTotalScore = getAllS != null && count !=0 ? (double)getAllS/count : 0.0;
            Double newTotalScore1 = getAllS1 != null && count1 !=0 ? (double)getAllS1/count1 : 0.0;
            Double averageScore = newTotalScore + newTotalScore1;
            one.setScores(averageScore); // 假设存在 averageScore 字段
            publishaMapper.updateTotal(one);
        } else {
            if (kind == 1){
                getAllS += scoreToAdd;
            }else {
                getAllS1 += scoreToAdd;
            }
            Double newTotalScore = getAllS != null ? getAllS/1 : 0.0;
            Double newTotalScore1 = getAllS1 != null ? getAllS1/1 : 0.0;
            Double averageScore = newTotalScore + newTotalScore1;
            one.setScores(averageScore); // 假设存在 averageScore 字段
            publishaMapper.insertTotal(one); // 插入新的记录
        }
        return publishaMapper.submitEvaluation(id, userId, voterId, scoreToAdd,kind);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submitEvaluation1(Integer rnId, Integer userId, Integer leaderId, Double evaluationRating) {
        publishaMapper.updataOneLE(rnId, userId, leaderId, evaluationRating);
        Publish publish1 = new Publish();
        publish1.setEmployeeId(userId);
        publish1.setRnId(rnId);
        Publish one1 = publishaMapper.getOne1(publish1);

        List<Publish> publish = publishaMapper.getPublish(userId, one1.getYearQuarter());

        // 4. 计算当前 rnId 下的优秀比例（小数格式，如 0.3、0.5）
        Double mygood = publishaMapper.getmygood(rnId);
        // 处理边界情况：mygood 为 null（无数据时），默认按 0 处理
        double excellentRatio = mygood != null ? mygood.doubleValue() : 0.0;
        // 5. 核心校验：优秀比例 > 0.5 时，触发回滚并提示
        if (excellentRatio > 0.5) {
            // 手动触发事务回滚（确保即使后续无异常也回滚）
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            throw new IllegalArgumentException("已超过 50% 上限，评价提交失败！");
        }

        // 初始化总分为0
        double currentScore = 0; // 当前评分

        // 标记是否存在特定身份类型
        boolean hasType1 = false;
        boolean hasType3 = false;
        boolean hasType2 = false;
        boolean hasType5 = false;
        // 统计特定身份类型的数量
        int countType4 = 0;

        // 获取每个身份的分数
        double scoreType1 = 0;
        double scoreType2 = 0;
        double scoreType3 = 0;
        double scoreType4 = 0;
        double scoreType5 = 0;

        // 遍历 publish 列表，统计不同类型的身份及其分数
        for (Publish p : publish) {
            if (p.getIdentityType() == 1) {
                hasType1 = true;
                scoreType1 = p.getScore(); // 获取身份1的分数
            } else if (p.getIdentityType() == 2) {
                hasType2 = true;
                scoreType2 = p.getScore(); // 获取身份2的分数
            } else if (p.getIdentityType() == 3) {
                hasType3 = true;
                scoreType3 = p.getScore(); // 获取身份3的分数
            } else if (p.getIdentityType() == 5) {
                hasType5 = true;
                scoreType5 = p.getScore(); // 获取身份5的分数
            } else if (p.getIdentityType() == 4) {
                countType4++;
                scoreType4 += p.getScore(); // 累加身份4的分数
            }
        }

        // 根据不同的身份组合计算当前评分的比例系数
        if (hasType1) {
            // 主要领导（身份类型 1 或 5）占 0.6
            currentScore = scoreType1 * 0.6;

            if (hasType3 && countType4 > 0) {
                // 组合 1, 3, 4
                currentScore += scoreType3 * 0.2; // 项目分管领导占 0.2
                // 项目领导平分剩余的 0.2
                double scorePerType4 = 0.2 / countType4;
                currentScore += scorePerType4 * scoreType4; // 累加所有项目领导的分数
            } else if (hasType3) {
                // 组合 1, 3
                currentScore += scoreType3 * 0.4; // 项目分管领导占 0.4
            } else if (countType4 > 0) {
                // 组合 1, 4
                // 项目领导平分剩余的 0.4
                double scorePerType4 = 0.4 / countType4;
                currentScore += scorePerType4 * countType4; // 累加所有项目领导的分数
            }
        } else if (hasType2 && hasType5) {
            // 组合 2, 5
            currentScore = scoreType5 * 0.6; // 主要领导占 0.6
            currentScore += scoreType2 * 0.4; // 行政分管领导占 0.4
        } else {
            // 不符合前面任何条件时，所有人平分总分
            int totalMembers = publish.size();
            if (totalMembers > 0) {
                double totalScore = publish.stream().mapToDouble(Publish::getScore).sum();
                currentScore = totalScore / totalMembers;
            } else {
                currentScore = 0; // 如果没有成员，分数为0
            }
        }

        // 确保 currentScore 是有效值
        if (Double.isInfinite(currentScore) || Double.isNaN(currentScore)) {
            currentScore = 0.0;
        }

        Total total = totalMapper.selectById(userId, one1.getYearQuarter());
        // 将总分保存到数据库或其他操作
        if (total != null) {
            total.setQuiltScore(currentScore);
            publishaMapper.updateTotal1(total);
        } else {
            total = new Total();
            total.setEmployeeId(userId);
            total.setYearQuarter(one1.getYearQuarter());
            total.setQuiltScore(currentScore);
            publishaMapper.insertTotal1(total); // 插入新的记录
        }

        return 1;
    }
    @Override
    public List<DemocraticEvaluation> getmyDE(DemocraticEvaluation democraticEvaluation) {
        return publishaMapper.getmyDE(democraticEvaluation);
    }

    @Override
    public List<DemocraticEvaluation> getallpublish(DemocraticEvaluation democraticEvaluation) {
        String year = publishaMapper.getre(democraticEvaluation.getRnId());
        democraticEvaluation.setYearQuarter(year);
        return publishaMapper.getallpublish(democraticEvaluation);
    }

    @Override
    public List<Publish> getmyLe(Publish publish) {
        return publishaMapper.getmyLe(publish);
    }


}
