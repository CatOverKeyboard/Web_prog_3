<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:useBean id="results" class="lab3.model.ResultsBean" scope="session"/>
<c:set var="root" value="${pageContext.request.contextPath}"/>
<c:set var="items" value="${results.items}"/>
<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Лабораторная работа №3</title>
    <link rel="stylesheet" href="${root}/static/style.css">
</head>
<body>
<header>
    <strong><c:out value="${initParam.student}"/></strong>
    <span>Группа <c:out value="${initParam.group}"/></span>
    <span>Вариант <c:out value="${initParam.variant}"/></span>
</header>

<main>
    <section>
        <h2>Область</h2>
        <canvas id="plot" width="480" height="480">График области</canvas>
        <p id="plot-message" class="message" role="alert"></p>
    </section>

    <section>
        <h2>Проверка точки</h2>
        <form id="form" action="${root}/controller" method="get" autocomplete="off" novalidate>
            <label for="x">X (от -3 до 5)</label>
            <input type="text" id="x" name="x" inputmode="text" maxlength="14">
            <p id="x-error" class="message" role="alert"></p>

            <fieldset>
                <legend>Y</legend>
                <div class="options">
                    <c:forEach var="value" begin="0" end="8">
                        <button type="button" class="y-button" data-y="${value - 5}">${value - 5}</button>
                    </c:forEach>
                </div>
                <input type="hidden" id="y" name="y">
            </fieldset>
            <p id="y-error" class="message" role="alert"></p>

            <fieldset>
                <legend>R</legend>
                <div class="options">
                    <c:forEach var="value" begin="1" end="5">
                        <label class="r-option">
                            <input type="checkbox" name="r" value="${value}"
                                   ${not empty items and items[0].r == value ? 'checked' : ''}> ${value}
                        </label>
                    </c:forEach>
                </div>
            </fieldset>
            <p id="r-error" class="message" role="alert"></p>

            <button type="submit" class="submit">Проверить</button>
        </form>
    </section>

    <section class="wide">
        <h2>Предыдущие проверки</h2>
        <div class="scroll">
            <table id="results">
                <thead>
                <tr><th>X</th><th>Y</th><th>R</th><th>Результат</th><th>Время</th></tr>
                </thead>
                <tbody>
                <c:forEach var="item" items="${items}">
                    <tr data-x="${item.x}" data-y="${item.y}" data-r="${item.r}" data-hit="${item.hit}">
                        <td>${item.x}</td>
                        <td>${item.y}</td>
                        <td>${item.r}</td>
                        <td class="${item.hit ? 'hit' : 'miss'}">${item.hit ? 'Попала' : 'Не попала'}</td>
                        <td>${item.time}</td>
                    </tr>
                </c:forEach>
                <c:if test="${empty items}">
                    <tr><td colspan="5">Проверок пока нет</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </section>
</main>
<script src="${root}/static/script.js"></script>
</body>
</html>
