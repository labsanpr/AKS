<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
    <xsl:output method="html" encoding="UTF-8" omit-xml-declaration="yes"/>
    <xsl:param name="base" select="'/api'"/>
    <xsl:param name="suffix" select="'?format=xml'"/>

    <xsl:template match="/">
        <html lang="ru">
            <head>
                <meta charset="utf-8"/>
                <meta name="viewport" content="width=device-width, initial-scale=1"/>
                <title>Ученики и репетиторы</title>
                <style>
                    body { max-width: 52rem; margin: 2rem auto; padding: 0 1rem; font: 1rem/1.6 system-ui, sans-serif; color: #172436; }
                    nav { display: flex; flex-wrap: wrap; gap: 1.25rem; border-bottom: 1px solid #d5dee9; padding-bottom: .75rem; }
                    a { color: #1556a0; }
                    dt { font-weight: 600; }
                    dd { margin: 0 0 .75rem; overflow-wrap: anywhere; }
                    li + li { margin-top: .35rem; }
                </style>
            </head>
            <body>
                <nav aria-label="Разделы">
                    <a href="{$base}/students{$suffix}">Ученики</a>
                    <a href="{$base}/tutors{$suffix}">Репетиторы</a>
                </nav>
                <main>
                    <xsl:apply-templates select="students | tutors | student | tutor | error"/>
                </main>
            </body>
        </html>
    </xsl:template>

    <xsl:template match="students">
        <h1>Ученики</h1>
        <xsl:choose>
            <xsl:when test="student">
                <ul>
                    <xsl:for-each select="student">
                        <li>
                            <a href="{$base}/students/{id}{$suffix}"><xsl:value-of select="fullName"/></a>
                            <xsl:text> · класс / курс </xsl:text><xsl:value-of select="grade"/>
                        </li>
                    </xsl:for-each>
                </ul>
            </xsl:when>
            <xsl:otherwise><p>Список учеников пуст.</p></xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:template match="tutors">
        <h1>Репетиторы</h1>
        <xsl:choose>
            <xsl:when test="tutor">
                <ul>
                    <xsl:for-each select="tutor">
                        <li>
                            <a href="{$base}/tutors/{id}{$suffix}"><xsl:value-of select="fullName"/></a>
                            <xsl:text> · </xsl:text><xsl:value-of select="subject"/>
                        </li>
                    </xsl:for-each>
                </ul>
            </xsl:when>
            <xsl:otherwise><p>Список репетиторов пуст.</p></xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:template match="student">
        <h1><xsl:value-of select="fullName"/></h1>
        <dl>
            <dt>ID ученика</dt><dd><xsl:value-of select="id"/></dd>
            <dt>Класс / курс</dt><dd><xsl:value-of select="grade"/></dd>
            <dt>Цель подготовки</dt>
            <dd>
                <xsl:choose>
                    <xsl:when test="normalize-space(targetExam)"><xsl:value-of select="targetExam"/></xsl:when>
                    <xsl:otherwise>Не указана</xsl:otherwise>
                </xsl:choose>
            </dd>
            <dt>Репетитор</dt>
            <dd>
                <xsl:choose>
                    <xsl:when test="normalize-space(tutorId)">
                        <a href="{$base}/tutors/{tutorId}{$suffix}">Репетитор №<xsl:value-of select="tutorId"/></a>
                    </xsl:when>
                    <xsl:otherwise>Не назначен</xsl:otherwise>
                </xsl:choose>
            </dd>
        </dl>
    </xsl:template>

    <xsl:template match="tutor">
        <h1><xsl:value-of select="fullName"/></h1>
        <dl>
            <dt>ID репетитора</dt><dd><xsl:value-of select="id"/></dd>
            <dt>Предмет</dt><dd><xsl:value-of select="subject"/></dd>
            <dt>Стоимость часа</dt><dd><xsl:value-of select="hourlyRate"/></dd>
            <dt>Стаж (лет)</dt><dd><xsl:value-of select="experienceYears"/></dd>
        </dl>
        <h2>Ученики репетитора</h2>
        <xsl:choose>
            <xsl:when test="studentIds/studentId">
                <ul>
                    <xsl:for-each select="studentIds/studentId">
                        <li><a href="{$base}/students/{.}{$suffix}">Ученик №<xsl:value-of select="."/></a></li>
                    </xsl:for-each>
                </ul>
            </xsl:when>
            <xsl:otherwise><p>Учеников пока нет.</p></xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:template match="error">
        <h1>Ошибка <xsl:value-of select="status"/></h1>
        <p><xsl:value-of select="message"/></p>
    </xsl:template>
</xsl:stylesheet>
