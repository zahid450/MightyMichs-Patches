package app.zee.patches.com.storymatrix.drama

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * DramaBox Unlock Premium updated for 7.4.1 verified method descriptors.
 * Note: Server-side entitlement/DRM checks may still apply.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Forces DramaBox VIP and local section/chapter lock gates using verified 7.4.1 descriptors. Server-side DRM may still apply.",
    default = true,
) {
    compatibleWith(DramaBoxCompatibility.DRAMABOX)

    execute {
        val returnTrueZ = """
            const/4 v0, 0x1
            return v0
        """
        val returnFalseZ = """
            const/4 v0, 0x0
            return v0
        """
        val returnZeroI = """
            const/4 v0, 0x0
            return v0
        """
        val returnBoxedFalse = """
            sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
            return-object v0
        """
        val returnBoxedZero = """
            const/4 v0, 0x0
            invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            return-object v0
        """
        val returnBoxedOne = """
            const/4 v0, 0x1
            invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;
            move-result-object v0
            return-object v0
        """

        fun patchMethod(
            cls: String,
            name: String,
            returnType: String,
            params: List<String> = emptyList(),
            smali: String,
        ): Boolean {
            return try {
                Fingerprint(
                    definingClass = cls,
                    name = name,
                    returnType = returnType,
                    parameters = params,
                ).method.addInstructions(0, smali)
                true
            } catch (_: Exception) {
                false
            }
        }

        // --- Primitive Z methods (no params) ---
        val trueZ = listOf(
            "Lcom/storymatrix/drama/api/login/UserInfo;" to "isVip",
            "Lcom/storymatrix/drama/api/login/LoginResult;" to "isVip",
            "Lcom/lib/data/Record;" to "isVipType",
        )
        for ((cls, name) in trueZ) {
            patchMethod(cls, name, "Z", smali = returnTrueZ)
        }

        val falseZ = listOf(
            "Lcom/lib/data/ChapterInfo;" to "getChargeChapter",
            "Lcom/lib/data/ChapterVo;" to "getChargeChapter",
        )
        for ((cls, name) in falseZ) {
            patchMethod(cls, name, "Z", smali = returnFalseZ)
        }

        // --- Parameterized Kotlin helper methods (7.4.1) ---
        patchMethod(
            cls = "Lcom/lib/data/ChapterListBeanKt;",
            name = "isFree",
            returnType = "Z",
            params = listOf("Lcom/lib/data/ChapterBean;"),
            smali = returnTrueZ,
        )
        patchMethod(
            cls = "Lcom/lib/data/SectionKt;",
            name = "needPay",
            returnType = "Z",
            params = listOf("Lcom/lib/data/Select;"),
            smali = returnFalseZ,
        )

        // --- Primitive I methods ---
        patchMethod("Lcom/lib/data/ChapterBean;", "isCharge", "I", smali = returnZeroI)
        patchMethod("Lcom/lib/data/ChapterVo;", "isCharge", "I", smali = returnZeroI)
        patchMethod("Lcom/lib/data/ChapterVo;", "getChapterType", "I", smali = returnZeroI)

        // --- Boxed Boolean methods ---
        patchMethod(
            "Lcom/lib/data/Chapter;",
            "getChargeChapter",
            "Ljava/lang/Boolean;",
            smali = returnBoxedFalse,
        )

        // --- Boxed Integer methods (1 = VIP/Free, 0 = not charged/not pay) ---
        val boxedOne = listOf(
            "Lcom/lib/data/SubInfoList;" to "isVip",
            "Lcom/lib/data/ChapterList;" to "isVip",
            "Lcom/lib/data/Section;" to "isFree",
            "Lcom/lib/data/UnlockData;" to "isVipTheater",
        )
        for ((cls, name) in boxedOne) {
            patchMethod(cls, name, "Ljava/lang/Integer;", smali = returnBoxedOne)
        }

        val boxedZero = listOf(
            "Lcom/lib/data/Chapter;" to "isCharge",
            "Lcom/lib/data/Chapter;" to "isPay",
            "Lcom/lib/data/Chapter;" to "getChapterType",
            "Lcom/lib/data/ChapterInfo;" to "getChapterType",
            "Lcom/lib/data/ChapterInfo;" to "getPayChapterNum",
        )
        for ((cls, name) in boxedZero) {
            patchMethod(cls, name, "Ljava/lang/Integer;", smali = returnBoxedZero)
        }
    }
}
