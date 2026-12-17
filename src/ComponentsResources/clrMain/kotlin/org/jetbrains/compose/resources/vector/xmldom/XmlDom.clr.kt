/*
 * Copyright 2024 JetBrains s.r.o. and respective authors and developers.
 * Use of this source code is governed by the Apache 2.0 license.
 *
 * DotKtX: the vector-drawable XML DOM on System.Xml (upstream JVM uses org.w3c.dom, Apple uses NSXMLParser).
 * Compiled in both stages so it is type-checked before compose.ui lands; used by toXmlElement() (clrUiMain).
 */

package org.jetbrains.compose.resources.vector.xmldom

internal fun parseXmlElement(bytes: ByteArray): Element {
    val document = System.Xml.XmlDocument()
    document.LoadXml(bytes.decodeToString().removePrefix("\uFEFF"))
    return ClrXmlElement(document.DocumentElement ?: throw MalformedXMLException("missing root element"))
}

internal open class ClrXmlNode(val node: System.Xml.XmlNode) : Node {
    override val textContent: String? get() = node.InnerText
    override val nodeName: String get() = node.Name
    override val localName: String get() = node.LocalName
    override val namespaceURI: String get() = node.NamespaceURI
    override val childNodes: NodeList
        get() {
            val children = node.ChildNodes
            return object : NodeList {
                override fun item(i: Int): Node = wrap(children.Item(i)!!)
                override val length: Int = children.Count
            }
        }

    override fun lookupPrefix(namespaceURI: String): String = node.GetPrefixOfNamespace(namespaceURI)

    companion object {
        fun wrap(node: System.Xml.XmlNode): Node =
            if (node is System.Xml.XmlElement) ClrXmlElement(node) else ClrXmlNode(node)
    }
}

internal class ClrXmlElement(val element: System.Xml.XmlElement) : ClrXmlNode(element), Element {
    override fun getAttributeNS(nameSpaceURI: String, localName: String): String =
        element.GetAttribute(localName, nameSpaceURI)

    override fun getAttribute(name: String): String = element.GetAttribute(name)
}
