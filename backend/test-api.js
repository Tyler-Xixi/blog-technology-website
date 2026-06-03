const http = require('http');

const data = JSON.stringify({
    type: 'test',
    authorName: 'test',
    content: 'test report content'
});

const options = {
    hostname: 'localhost',
    port: 8080,
    path: '/userPost/submit',
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Content-Length': data.length
    }
};

const req = http.request(options, (res) => {
    console.log(`Status Code: ${res.statusCode}`);
    res.setEncoding('utf8');
    res.on('data', (chunk) => {
        console.log('Response:', chunk);
    });
});

req.on('error', (e) => {
    console.error(`Problem with request: ${e.message}`);
    console.log('Make sure the application is running on port 8080');
});

req.write(data);
req.end();