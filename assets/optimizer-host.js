'use strict';
(function () {
  let port, worker, url;
  function stop() {
    if (worker) worker.terminate();
    worker = null;
    if (url) URL.revokeObjectURL(url);
    url = '';
  }
  function initialize(event) {
    if (event.source !== parent || port || event.data !== 'optimizer-port' || !event.ports[0]) return;
    port = event.ports[0];
    removeEventListener('message', initialize);
    port.onmessage = ({data}) => {
      if (data?.type === 'stop') { stop(); return; }
      if (!['prepare','run'].includes(data?.type)) return;
      try {
        if (!worker) {
          const source = '(' + eriduWorkerMain.toString() + ')();';
          url = URL.createObjectURL(new Blob([source], {type:'text/javascript'}));
          worker = new Worker(url);
          worker.onmessage = ({data}) => port.postMessage(data);
          worker.onerror = () => {
            stop();
            port.postMessage({type:'error', message:'The local calculation stopped. Try again.'});
          };
        }
        worker.postMessage(data);
      } catch (_) {
        stop();
        port.postMessage({type:'error', id:data.id, message:'Could not start the offline solver.'});
      }
    };
    port.postMessage({type:'online'});
  }
  addEventListener('message', initialize);
  addEventListener('pagehide',stop);
})();
