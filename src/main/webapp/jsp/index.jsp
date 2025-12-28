<%@ page contentType="text/html;charset=UTF-8" %>
<html lang="en">

<head>
    <%@ include file="globals.jsp" %>
        <title>4US</title>
        <link rel="stylesheet" href="/forus/css/index.css">
</head>

<body>
    <jsp:include page="/jsp/navbar.jsp" />

    <main>
        <div id="hero-section">
            <div id="hero-title-container">
                <h1 class="hero-title">A place for</h1>
                <h1 class="hero-title">university students.</h1>
                <h1 id="hero-main-title" class="hero-title">A PLACE FOR US.</h1>
            </div>
        </div>
        <div class="page-content">
            <div id="home-title-container">
                <h2 id="home-title">What's in 4US?</h2>
            </div>
            <div id="cards-container">
                <div class="card">
                    <img class="card-image" src="/forus/media/docs.svg">
                    <h3>Notes</h3>
                    <p>
                        Find and share notes
                        on academic courses
                    </p>
                    <a class="primary-button" href="/forus/show-saved-note-servlet">Discover</a>
                </div>
                <div class="card">
                    <img class="card-image" id="middle-card" src="/forus/media/forum.svg">
                    <h3>Forum</h3>
                    <p>
                        Ask and answer
                        questions about
                        academic topics
                    </p>
                    <a class="primary-button" href="/forus/forum">Discover</a>
                </div>
                <div class="card">
                    <img class="card-image" src="/forus/media/rate.svg">
                    <h3>Reviews</h3>
                    <p>
                        Write and read
                        reviews about
                        academic courses
                    </p>
                    <a class="primary-button" href="/forus/reviews">Discover</a>
                </div>
            </div>
        </div>
    </main>

    <%@ include file="/html/footer.html" %>
</body>

</html>