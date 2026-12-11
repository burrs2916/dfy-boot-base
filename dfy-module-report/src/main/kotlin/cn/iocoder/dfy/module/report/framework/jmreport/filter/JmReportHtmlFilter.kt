package cn.iocoder.dfy.module.report.framework.jmreport.filter

import org.slf4j.LoggerFactory
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.PrintWriter
import java.nio.charset.StandardCharsets
import javax.servlet.FilterChain
import javax.servlet.ServletException
import javax.servlet.http.HttpServletRequest
import javax.servlet.http.HttpServletResponse
import javax.servlet.http.HttpServletResponseWrapper

/**
 * 积木报表HTML过滤器
 * 专门用于处理报表相关的HTML内容修改
 *
 * @author 芋道源码
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
class JmReportHtmlFilter : OncePerRequestFilter() {

    private val log = LoggerFactory.getLogger(JmReportHtmlFilter::class.java)
    private val INJECTION_MARKER_BODY = "<body"

    @Throws(ServletException::class, IOException::class)
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val uri = request.requestURI

        if (uri.contains("/jmreport/")) {
            // 只处理报表请求
            processReportRequest(request, response, filterChain)
        } else {
            // 非报表相关请求直接放行
            filterChain.doFilter(request, response)
        }
    }

    /**
     * 处理报表请求
     *
     * @param request 请求对象
     * @param response 响应对象
     * @param filterChain 过滤器链
     */
    @Throws(ServletException::class, IOException::class)
    private fun processReportRequest(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        // 包装响应对象，以便修改响应内容
        val responseWrapper = ResponseWrapper(response)

        // 继续过滤链
        filterChain.doFilter(request, responseWrapper)

        // 获取原始响应内容
        val content = responseWrapper.getContentAsString()

        // 只处理HTML响应
        val contentType = response.contentType
        if (contentType != null && contentType.contains("text/html")) {
            // 处理报表内容
            val modifiedContent = processReportContent(content)

            // 写回修改后的内容
            response.setContentLength(modifiedContent.toByteArray(StandardCharsets.UTF_8).size)
            response.writer.write(modifiedContent)
            response.writer.flush()
        } else {
            // 非HTML内容直接写回
            response.outputStream.write(responseWrapper.getContentAsByteArray())
            response.outputStream.flush()
        }
    }

    /**
     * 处理报表内容
     *
     * @param content 原始HTML内容
     * @return 处理后的HTML内容
     */
    private fun processReportContent(content: String): String {
        return try {
            log.info("原始报表请求响应内容长度: {}", content.length)
//            log.info("原始报表请求响应内容: {}", content)

            // 删除积木报表品牌元素和版权信息
            var modifiedContent = removeJimuReportBrandElements(content)

            // 注入JavaScript代码，用于动态移除favicon
            modifiedContent = injectFaviconRemovalScript(modifiedContent)

            modifiedContent

        } catch (e: Exception) {
            log.error("处理报表响应内容失败", e)
            content
        }
    }

    /**
     * 注入移除favicon的JavaScript代码
     *
     * @param content HTML内容
     * @return 注入JavaScript代码后的HTML内容
     */
    private fun injectFaviconRemovalScript(content: String): String {
        // 创建要注入的JavaScript代码
        val scriptToInject = """
            <script>
            // 立即执行一次
            (function() {
                // 移除所有favicon链接
                var links = document.querySelectorAll('link[rel*="icon"], link[rel*="shortcut"]');
                links.forEach(function(link) {
                    link.parentNode.removeChild(link);
                });
                
                // 添加空favicon
                var emptyFavicon = document.createElement('link');
                emptyFavicon.rel = 'icon';
                emptyFavicon.href = 'data:,';
                document.head.appendChild(emptyFavicon);
            })();
            
            // 页面加载完成后再执行一次，确保处理动态添加的favicon
            document.addEventListener('DOMContentLoaded', function() {
                // 移除所有favicon链接
                var links = document.querySelectorAll('link[rel*="icon"], link[rel*="shortcut"]');
                links.forEach(function(link) {
                    link.parentNode.removeChild(link);
                });
                
                // 添加空favicon
                var emptyFavicon = document.createElement('link');
                emptyFavicon.rel = 'icon';
                emptyFavicon.href = 'data:,';
                document.head.appendChild(emptyFavicon);
                
                // 监听动态添加的元素
                var observer = new MutationObserver(function(mutations) {
                    mutations.forEach(function(mutation) {
                        if (mutation.addedNodes) {
                            mutation.addedNodes.forEach(function(node) {
                                if (node.tagName === 'LINK' && 
                                   (node.rel.indexOf('icon') !== -1 || node.rel.indexOf('shortcut') !== -1)) {
                                    node.parentNode.removeChild(node);
                                }
                            });
                        }
                    });
                });
                
                // 配置观察器
                observer.observe(document.head, { 
                    childList: true, 
                    subtree: true 
                });
            });
            </script>
        """.trimIndent()

        // 检查HTML内容是否包含</head>标签
        if (content.contains("</head>")) {
            // 在</head>标签前插入脚本
            return content.replace("</head>", "$scriptToInject</head>")
        } else if (content.contains("<body")) {
            // 如果没有</head>标签，在<body标签前插入脚本
            return content.replace("<body", "$scriptToInject<body")
        }

        // 如果都没有找到，则在HTML开头插入脚本
        return "$scriptToInject$content"
    }

    /**
     * 删除积木报表品牌元素和版权信息
     *
     * @param content 原始HTML内容
     * @return 删除品牌元素后的HTML内容
     */
    private fun removeJimuReportBrandElements(content: String): String {
        return try {
            var modifiedContent = content

            // 删除报表页面的版权信息 (v-if="!customLogo.enable")
            val reportFooterPattern = "<div class=\"layout-footer\"[^>]*v-if=\"!customLogo\\.enable\"[^>]*>.*?</div>"
            modifiedContent = modifiedContent.replace(reportFooterPattern.toRegex(), "")

            // 删除浮动帮助菜单的script模板
            val footerHelpTemplatePattern = "<script type=\"text/x-template\" id=\"footer-help-template\">.*?</script>"
            modifiedContent = modifiedContent.replace(footerHelpTemplatePattern.toRegex(), "")

            // 删除悬浮导航组件
            val hoverNavigatePattern = "<j-hover-navigate[^>]*>.*?</j-hover-navigate>"
            modifiedContent = modifiedContent.replace(hoverNavigatePattern.toRegex(), "")

            // 删除自闭合的悬浮导航组件
            val hoverNavigateSelfClosingPattern = "<j-hover-navigate[^>]*/>"
            modifiedContent = modifiedContent.replace(hoverNavigateSelfClosingPattern.toRegex(), "")

            // 修改页面头部标题为自定义内容
            modifiedContent = replaceHeaderTitleWithCustomContent(modifiedContent)

            // 如果正则匹配失败，使用更精确的字符串查找方式
            if (modifiedContent.contains("Copyright &copy;2024 北京敲敲云科技 出品") ||
                modifiedContent.contains("帮助中心") ||
                modifiedContent.contains("视频教程") ||
                modifiedContent.contains("BUG反馈") ||
                modifiedContent.contains("<j-hover-navigate") ||
                modifiedContent.contains("aui-logo") ||
                modifiedContent.contains("jimureport.com")) {
                modifiedContent = removeJimuReportBrandElementsByStringSearch(modifiedContent)
            }

            log.info("已删除积木报表品牌元素、版权信息、帮助菜单、悬浮导航，并替换头部标题为自定义内容")
            modifiedContent

        } catch (e: Exception) {
            log.error("删除积木报表品牌元素失败", e)
            content
        }
    }

    /**
     * 通过字符串查找方式删除积木报表品牌元素
     *
     * @param content 原始HTML内容
     * @return 删除品牌元素后的HTML内容
     */
    private fun removeJimuReportBrandElementsByStringSearch(content: String): String {
        // 删除包含版权信息的layout-footer div标签
        var modifiedContent = removeCopyrightFooterDivs(content)

        // 删除帮助菜单相关的script模板
        modifiedContent = removeHelpMenuScriptTemplate(modifiedContent)

        // 删除悬浮导航组件标签
        modifiedContent = removeFloatingNavigationTags(modifiedContent)

        // 修改页面头部标题为自定义内容
        modifiedContent = replaceHeaderTitleWithCustomContent(modifiedContent)

        // 替换特定的shortcut icon链接为title元素
        modifiedContent = replaceShortcutIconWithTitle(modifiedContent)

        return modifiedContent
    }

    /**
     * 替换特定的shortcut icon链接为title元素
     * 将 <link rel="shortcut icon" href="drag/list/core/img/logo.png?v=1754547325.10" type="image/x-ico">
     * 替换为 <title>可视化Web报表工具</title>
     */
    private fun replaceShortcutIconWithTitle(content: String): String {
        return try {
            // 检查原始内容中是否包含shortcut icon链接
            val containsShortcutIcon = content.contains("shortcut icon") ||
                    content.contains("favicon") ||
                    content.contains("/jmreport/desreport_/corelib/logo.png")

            if (containsShortcutIcon) {
                log.info("检测到原始HTML内容中包含shortcut icon链接，准备删除")
            }

            var modifiedContent = content

            // 使用多种模式匹配所有可能的shortcut icon链接格式
            val patterns = listOf(
                // 标准格式
                "<link\\s+rel=\"shortcut\\s+icon\"[^>]*>",
                // 属性顺序可能不同
                "<link[^>]*rel=\"shortcut\\s+icon\"[^>]*>",
                // 单引号版本
                "<link[^>]*rel='shortcut\\s+icon'[^>]*>",
                // 特定URL模式
                "<link[^>]*href=\"/jmreport/desreport_/corelib/logo.png[^\"]*\"[^>]*>",
                // 无空格版本
                "<link[^>]*rel=\"shortcuticon\"[^>]*>",
                // favicon通用匹配
                "<link[^>]*rel=\"icon\"[^>]*>",
                // favicon单引号版本
                "<link[^>]*rel='icon'[^>]*>"
            )

            // 应用所有模式
            for (pattern in patterns) {
                val regex = Regex(pattern)
                val matches = regex.findAll(modifiedContent)
                val matchCount = matches.count()

                if (matchCount > 0) {
                    log.info("使用模式 '$pattern' 匹配到 $matchCount 个shortcut icon链接")
                    modifiedContent = modifiedContent.replace(regex, "")
                }
            }

            // 替换页面标题
            val titlePattern = Regex("<title>[^<]*</title>")
            val titleReplacement = "<title>可视化Web报表工具</title>"

            // 如果存在title标签则替换，否则添加到head标签中
            if (modifiedContent.contains("<title>")) {
                modifiedContent = modifiedContent.replace(titlePattern, titleReplacement)
                log.info("成功替换页面标题为：可视化Web报表工具")
            } else if (modifiedContent.contains("<head>")) {
                // 如果没有title标签但有head标签，则在head标签后添加title和空favicon
                modifiedContent = modifiedContent.replace("<head>", "<head>\n    $titleReplacement\n    <link rel=\"icon\" href=\"data:,\">")
                log.info("成功添加页面标题和空favicon")
            }

            // 检查处理后的内容是否仍包含shortcut icon链接
            val stillContainsShortcutIcon = modifiedContent.contains("shortcut icon") ||
                    modifiedContent.contains("favicon") ||
                    modifiedContent.contains("/jmreport/desreport_/corelib/logo.png")

            if (stillContainsShortcutIcon) {
                log.warn("处理后的HTML内容中仍然包含shortcut icon链接，可能需要更精确的匹配模式")
            } else if (modifiedContent != content) {
                log.info("成功处理shortcut icon链接和页面标题")
            }

            modifiedContent
        } catch (e: Exception) {
            log.error("替换shortcut icon链接时发生错误", e)
            content
        }
    }

    /**
     * 删除包含版权信息的layout-footer div标签
     */
    private fun removeCopyrightFooterDivs(content: String): String {
        var modifiedContent = content
        var searchIndex = 0

        while (searchIndex < modifiedContent.length) {
            val startIndex = modifiedContent.indexOf("<div class=\"layout-footer", searchIndex)
            if (startIndex == -1) break

            // 查找这个div的结束位置
            val divStart = startIndex
            val divOpenEnd = modifiedContent.indexOf(">", divStart)
            if (divOpenEnd == -1) break

            // 计算嵌套的div标签
            var divCount = 1
            var currentIndex = divOpenEnd + 1

            while (divCount > 0 && currentIndex < modifiedContent.length) {
                val nextDivStart = modifiedContent.indexOf("<div", currentIndex)
                val nextDivEnd = modifiedContent.indexOf("</div>", currentIndex)

                if (nextDivEnd == -1) break

                if (nextDivStart != -1 && nextDivStart < nextDivEnd) {
                    divCount++
                    currentIndex = nextDivStart + 4
                } else {
                    divCount--
                    if (divCount == 0) {
                        // 找到匹配的结束标签，检查这个div是否包含版权信息
                        val endIndex = nextDivEnd + 6 // "</div>".length
                        val divContent = modifiedContent.substring(startIndex, endIndex)

                        if (divContent.contains("Copyright &copy;2024 北京敲敲云科技 出品") ||
                            divContent.contains("积木官网") ||
                            divContent.contains("github.com/jeecgboot/JimuReport")) {
                            // 删除这个包含版权信息的div
                            modifiedContent = modifiedContent.substring(0, startIndex) + modifiedContent.substring(endIndex)
                            // 重新从当前位置开始搜索
                            searchIndex = startIndex
                            break
                        } else {
                            // 这个div不包含版权信息，继续搜索下一个
                            searchIndex = endIndex
                            break
                        }
                    }
                    currentIndex = nextDivEnd + 6
                }
            }

            // 如果没有找到匹配的结束标签，跳过这个div
            if (divCount > 0) {
                searchIndex = divOpenEnd + 1
            }
        }

        return modifiedContent
    }

    /**
     * 删除帮助菜单相关的script模板
     */
    private fun removeHelpMenuScriptTemplate(content: String): String {
        var modifiedContent = content
        var searchIndex = 0

        while (searchIndex < modifiedContent.length) {
            val startIndex = modifiedContent.indexOf("<script type=\"text/x-template\" id=\"footer-help-template\">", searchIndex)
            if (startIndex == -1) break

            // 查找对应的结束标签
            val endIndex = modifiedContent.indexOf("</script>", startIndex)
            if (endIndex == -1) break

            val adjustedEndIndex = endIndex + 9 // "</script>".length

            // 检查script内容是否包含帮助相关信息
            val scriptContent = modifiedContent.substring(startIndex, adjustedEndIndex)
            if (scriptContent.contains("帮助中心") ||
                scriptContent.contains("视频教程") ||
                scriptContent.contains("BUG反馈") ||
                scriptContent.contains("floating-menu")) {
                // 删除这个script标签
                modifiedContent = modifiedContent.substring(0, startIndex) + modifiedContent.substring(adjustedEndIndex)
                // 重新从当前位置开始搜索
                searchIndex = startIndex
            } else {
                // 继续搜索下一个
                searchIndex = adjustedEndIndex
            }
        }

        return modifiedContent
    }

    /**
     * 删除悬浮导航组件标签
     */
    private fun removeFloatingNavigationTags(content: String): String {
        var modifiedContent = content
        var searchIndex = 0

        while (searchIndex < modifiedContent.length) {
            val startIndex = modifiedContent.indexOf("<j-hover-navigate", searchIndex)
            if (startIndex == -1) break

            // 查找标签结束位置
            val tagEnd = modifiedContent.indexOf(">", startIndex)
            if (tagEnd == -1) break

            // 检查是否为自闭合标签
            if (modifiedContent[tagEnd - 1] == '/') {
                // 自闭合标签，直接删除
                modifiedContent = modifiedContent.substring(0, startIndex) + modifiedContent.substring(tagEnd + 1)
                searchIndex = startIndex
            } else {
                // 查找对应的结束标签
                val endTagStart = modifiedContent.indexOf("</j-hover-navigate>", tagEnd)
                if (endTagStart == -1) {
                    // 没有找到结束标签，跳过
                    searchIndex = tagEnd + 1
                } else {
                    // 删除整个标签及其内容
                    val endTagEnd = endTagStart + 19 // "</j-hover-navigate>".length
                    modifiedContent = modifiedContent.substring(0, startIndex) + modifiedContent.substring(endTagEnd)
                    searchIndex = startIndex
                }
            }
        }

        return modifiedContent
    }

    /**
     * 替换页面头部标题为自定义内容
     */
    private fun replaceHeaderTitleWithCustomContent(content: String): String {
        return try {
            // 删除页面中的SVG logo图片
            var modifiedContent = removeSvgLogoImages(content)

            // 替换jimu-header标签为自定义标题
            modifiedContent = replaceJimuHeaderWithCustomTitle(modifiedContent)

            modifiedContent
        } catch (e: Exception) {
            log.error("替换页面头部标题失败", e)
            content
        }
    }

    /**
     * 删除页面中的SVG logo图片
     */
    private fun removeSvgLogoImages(content: String): String {
        var modifiedContent = content
        var searchIndex = 0

        while (searchIndex < modifiedContent.length) {
            val startIndex = modifiedContent.indexOf("<svg", searchIndex)
            if (startIndex == -1) break

            // 查找这个svg标签的结束位置
            val svgEnd = modifiedContent.indexOf(">", startIndex)
            if (svgEnd == -1) break

            // 检查这个svg是否包含aui-logo类
            val svgTag = modifiedContent.substring(startIndex, svgEnd + 1)
            if (svgTag.contains("class=\"aui-logo\"") || svgTag.contains("aui-logo")) {
                // 查找对应的结束标签
                val endTagStart = modifiedContent.indexOf("</svg>", svgEnd)
                if (endTagStart == -1) {
                    // 没有找到结束标签，跳过
                    searchIndex = svgEnd + 1
                } else {
                    // 删除整个svg标签
                    val endTagEnd = endTagStart + 6 // "</svg>".length
                    modifiedContent = modifiedContent.substring(0, startIndex) + modifiedContent.substring(endTagEnd)
                    // 重新从当前位置开始搜索
                    searchIndex = startIndex
                }
            } else {
                // 这个svg不是aui-logo，继续搜索下一个
                searchIndex = svgEnd + 1
            }
        }

        return modifiedContent
    }

    /**
     * 替换jimu-header标签为自定义标题
     */
    private fun replaceJimuHeaderWithCustomTitle(content: String): String {
        return try {
            var modifiedContent = content

            // 查找jimu-header span标签
            val searchPattern = "<span class=\"jimu-header\""
            val startIndex = modifiedContent.indexOf(searchPattern)

            if (startIndex != -1) {
                // 找到span标签的结束位置
                val endIndex = modifiedContent.indexOf("</span>", startIndex)
                if (endIndex != -1) {
                    val adjustedEndIndex = endIndex + "</span>".length

                    // 替换为带有报表图标的美化样式
                    val replacement = "<span class=\"jimu-header\" style=\"padding: 10px; font-size: 18px; border-top-left-radius: 15px; display: inline-flex; align-items: center;\">" +
                            "<i class=\"ivu-icon ivu-icon-md-stats\" style=\"font-size: 18px\"></i>" +
                            "<span style=\"margin-left: 8px\">数据报表</span>" +
                            "</span>"

                    val result = modifiedContent.substring(0, startIndex) + replacement + modifiedContent.substring(adjustedEndIndex)
                    log.info("成功替换jimu-header标签为自定义报表标题")
                    return result
                }
            }

            // 如果没有找到简单的jimu-header，尝试查找带有@click事件的复杂版本
            var searchIndex = 0
            while (searchIndex < modifiedContent.length) {
                val spanStartIndex = modifiedContent.indexOf("<span", searchIndex)
                if (spanStartIndex == -1) break

                // 查找这个span标签的结束位置
                val spanEnd = modifiedContent.indexOf(">", spanStartIndex)
                if (spanEnd == -1) break

                // 检查这个span是否包含jimu-header类和@click事件
                val spanTag = modifiedContent.substring(spanStartIndex, spanEnd + 1)
                if ((spanTag.contains("class=\"jimu-header\"") || spanTag.contains("jimu-header")) &&
                    spanTag.contains("@click")) {
                    // 查找对应的结束标签
                    val endTagStart = modifiedContent.indexOf("</span>", spanEnd)
                    if (endTagStart == -1) {
                        // 没有找到结束标签，跳过
                        searchIndex = spanEnd + 1
                    } else {
                        // 替换整个span标签为美化版本
                        val endTagEnd = endTagStart + 7 // "</span>".length
                        val replacement = "<span class=\"jimu-header\" style=\"padding: 10px; font-size: 18px; border-top-left-radius: 15px; display: inline-flex; align-items: center;\">" +
                                "<i class=\"ivu-icon ivu-icon-md-stats\" style=\"font-size: 18px\"></i>" +
                                "<span style=\"margin-left: 8px\">数据报表</span>" +
                                "</span>"
                        modifiedContent = modifiedContent.substring(0, spanStartIndex) + replacement + modifiedContent.substring(endTagEnd)
                        log.info("成功替换带@click事件的jimu-header标签为自定义报表标题")
                        // 重新从当前位置开始搜索
                        searchIndex = spanStartIndex + replacement.length
                    }
                } else {
                    // 这个span不是目标span，继续搜索下一个
                    searchIndex = spanEnd + 1
                }
            }

            modifiedContent
        } catch (e: Exception) {
            log.error("替换jimu-header标签为自定义标题时发生错误", e)
            content
        }
    }

    /**
     * 响应包装器，用于捕获响应内容
     */
    private class ResponseWrapper(response: HttpServletResponse) : HttpServletResponseWrapper(response) {
        private val outputStream = ByteArrayOutputStream()
        private var writer: PrintWriter? = null

        @Throws(IOException::class)
        override fun getWriter(): PrintWriter {
            if (writer == null) {
                writer = PrintWriter(outputStream)
            }
            return writer!!
        }

        @Throws(IOException::class)
        override fun flushBuffer() {
            writer?.flush()
            super.flushBuffer()
        }

        @Throws(IOException::class)
        fun getContentAsString(): String {
            writer?.flush()
            return outputStream.toString(StandardCharsets.UTF_8.name())
        }

        @Throws(IOException::class)
        fun getContentAsByteArray(): ByteArray {
            writer?.flush()
            return outputStream.toByteArray()
        }
    }
}