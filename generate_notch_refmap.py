#!/usr/bin/env python3
"""
generate_notch_refmap.py
=======================
将 Forge 编译出的 SRG refmap（mixins.myau.refmap.json）
转换为 Notch-名称的 refmap（mixins.myau.notch.refmap.json）。

这让你的 Mixin 在 OptiFine (纯 Notch 混淆) 环境下也能正确工作。

用法：
    python generate_notch_refmap.py [srg_refmap] [srgmap] [output]

    srg_refmap  ：Forge 生成的 refmap（默认：build/resources/main/mixins.myau.refmap.json）
    srgmap      ：SRG→Notch 映射文件（默认：srg_to_notch.csv）
    output      ：输出路径（默认：build/resources/main/mixins.myau.notch.refmap.json）

SRG→Notch 映射文件格式：
    每行一个映射：srg_name notch_name
    例如：
        func_70604_c net_minecraft_entity_EntityLivingBase_getHealth
        field_70180_af some_notch_field

注意：也可以用 Fabric tiny-remapper 直接处理，更精确。
"""

import json
import sys
import os

def load_srg_to_notch(mapping_file):
    """加载 SRG -> Notch 名映射"""
    m = {}
    if not os.path.exists(mapping_file):
        print(f"[warn] 映射文件不存在：{mapping_file}，将使用空映射（不转换）")
        return m
    with open(mapping_file, 'r', encoding='utf-8') as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith('#'):
                continue
            parts = line.split()
            if len(parts) >= 2:
                m[parts[0]] = parts[1]
    print(f"[info] 加载映射 {len(m)} 条 from {mapping_file}")
    return m

def remap_refmap(srg_refmap_path, mapping_file, output_path):
    with open(srg_refmap_path, 'r', encoding='utf-8') as f:
        refmap = json.load(f)

    srg_to_notch = load_srg_to_notch(mapping_file)

    def remap_value(v):
        """对字符串值做替换，保留格式前缀"""
        if isinstance(v, str):
            # Mixin 引用格式：LClassName;methodName(desc)V 或 Lname;field:Ltype;
            # 简单地对每个 SRG 名做字符串替换
            for srg, notch in srg_to_notch.items():
                v = v.replace(srg, notch)
        return v

    # refmap 结构：
    # {
    #   "mappings": { "MixinClass": { "memberRef": "srg_descriptor" } },
    #   "data": { "named:srg": { ... } }
    # }
    notch_refmap = json.loads(json.dumps(refmap))  # deep copy

    if "mappings" in notch_refmap:
        for mixin_class, members in notch_refmap["mappings"].items():
            for ref_key, ref_val in members.items():
                notch_refmap["mappings"][mixin_class][ref_key] = remap_value(ref_val)

    # 把 "named:srg" 的 key 也替换掉（有些 Mixin 版本用这个格式）
    if "data" in notch_refmap:
        for ns_key in list(notch_refmap["data"].keys()):
            ns_data = notch_refmap["data"][ns_key]
            for mixin_class, members in ns_data.items():
                for ref_key, ref_val in members.items():
                    notch_refmap["data"][ns_key][mixin_class][ref_key] = remap_value(ref_val)

    with open(output_path, 'w', encoding='utf-8') as f:
        json.dump(notch_refmap, f, indent=2)

    print(f"[ok] Notch refmap 已写入：{output_path}")

if __name__ == '__main__':
    srg_refmap  = sys.argv[1] if len(sys.argv) > 1 else "build/resources/main/mixins.myau.refmap.json"
    mapping_csv = sys.argv[2] if len(sys.argv) > 2 else "srg_to_notch.csv"
    output      = sys.argv[3] if len(sys.argv) > 3 else "build/resources/main/mixins.myau.notch.refmap.json"

    if not os.path.exists(srg_refmap):
        print(f"[error] SRG refmap 不存在：{srg_refmap}")
        print("  请先构建客户端：./gradlew build")
        sys.exit(1)

    remap_refmap(srg_refmap, mapping_csv, output)
